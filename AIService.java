import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;

// AI decision layer - uses Groq API to classify incidents
public class AIService {
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "openai/gpt-oss-20b";  // This model is available and working
    private String apiKey;
    private String lastError;

    public AIService() {
        this.apiKey = System.getenv("GROQ_API_KEY");
        this.lastError = null;
    }

    public String classifyIncident(String incident) {
        lastError = null;

        if (apiKey == null || apiKey.isEmpty()) {
            lastError = "GROQ_API_KEY not configured";
            return "API_KEY_MISSING";
        }

        try {
            String systemPrompt = "You are a cybersecurity incident classifier. Classify the incident into exactly one of: PHISHING, MALWARE, NETWORK_ATTACK. Return ONLY the category. Do not explain. Do not use markdown. Do not add punctuation.";
            String escapedIncident = escapeJsonString(incident);
            String escapedSystem = escapeJsonString(systemPrompt);

            String jsonBody = String.format(
                "{\"model\":\"%s\",\"messages\":[{\"role\":\"system\",\"content\":\"%s\"},{\"role\":\"user\",\"content\":\"%s\"}],\"temperature\":0.1,\"max_tokens\":200}",
                MODEL, escapedSystem, escapedIncident
            );

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(java.time.Duration.ofSeconds(30))
                .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int statusCode = response.statusCode();
            String responseBody = response.body();

            if (statusCode == 200) {
                // Successfully got a response from Groq
                String result = parseClassification(responseBody);
                if (!result.equals("UNKNOWN")) {
                    return result;
                }
                // If parsing returned UNKNOWN, lastError is already set
                return "UNKNOWN";
            } else if (statusCode == 401) {
                lastError = "HTTP 401 - Invalid API key";
                return "HTTP_ERROR";
            } else if (statusCode == 429) {
                lastError = "HTTP 429 - Rate limited by Groq";
                return "HTTP_ERROR";
            } else if (statusCode == 400) {
                String errorMsg = extractErrorMessage(responseBody);
                lastError = "HTTP 400 - " + errorMsg;
                return "HTTP_ERROR";
            } else if (statusCode >= 500) {
                lastError = "HTTP " + statusCode + " - Groq server error";
                return "HTTP_ERROR";
            } else {
                lastError = "HTTP " + statusCode;
                return "HTTP_ERROR";
            }

        } catch (java.net.ConnectException e) {
            lastError = "Cannot connect to Groq API";
            return "CONNECTION_ERROR";
        } catch (java.net.UnknownHostException e) {
            lastError = "Cannot resolve api.groq.com";
            return "CONNECTION_ERROR";
        } catch (java.net.SocketTimeoutException e) {
            lastError = "Request timeout";
            return "CONNECTION_ERROR";
        } catch (Exception e) {
            lastError = "Request error: " + e.getClass().getSimpleName();
            return "CONNECTION_ERROR";
        }
    }

    public String getLastError() {
        return lastError != null ? lastError : "Unknown error";
    }

    private String escapeJsonString(String str) {
        return str
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    private String parseClassification(String jsonResponse) {
        // Extract from the expected Groq response format:
        // {"choices":[{"message":{"content":"PHISHING","role":"assistant"},...},...]}
        
        // First, find the choices array
        int choicesIndex = jsonResponse.indexOf("\"choices\"");
        if (choicesIndex == -1) {
            lastError = "Malformed response: no choices field";
            return "UNKNOWN";
        }

        // Find the first message object
        int messageIndex = jsonResponse.indexOf("\"message\"", choicesIndex);
        if (messageIndex == -1) {
            lastError = "Malformed response: no message field";
            return "UNKNOWN";
        }

        // Find the content field within the message
        int contentIndex = jsonResponse.indexOf("\"content\"", messageIndex);
        if (contentIndex == -1) {
            lastError = "Malformed response: no content field";
            return "UNKNOWN";
        }

        // Extract the content value
        String contentValue = extractJsonFieldValue(jsonResponse, contentIndex);
        
        if (contentValue == null) {
            lastError = "Could not extract content field";
            return "UNKNOWN";
        }

        // Clean and normalize
        String normalized = contentValue.trim().toUpperCase();

        // Remove quotes if present
        if (normalized.startsWith("\"")) normalized = normalized.substring(1);
        if (normalized.endsWith("\"")) normalized = normalized.substring(0, normalized.length() - 1);
        
        normalized = normalized.trim();

        // Accept exact matches or single letter shortcuts (M for MALWARE, etc)
        if (normalized.equals("PHISHING")) {
            return "PHISHING";
        } else if (normalized.equals("MALWARE") || normalized.equals("M")) {
            return "MALWARE";
        } else if (normalized.equals("NETWORK_ATTACK") || normalized.equals("N")) {
            return "NETWORK_ATTACK";
        } else if (normalized.isEmpty()) {
            // If content is empty, try to extract from reasoning field as fallback
            String reasoningExtract = extractReasoningClassification(jsonResponse);
            if (reasoningExtract != null) {
                return reasoningExtract;
            }
            lastError = "Empty content from AI";
            return "UNKNOWN";
        } else {
            // Try to find the classification in the response if it's not exact
            if (normalized.contains("PHISHING")) {
                return "PHISHING";
            } else if (normalized.contains("MALWARE")) {
                return "MALWARE";
            } else if (normalized.contains("NETWORK_ATTACK")) {
                return "NETWORK_ATTACK";
            }
            
            lastError = "Unexpected response: " + normalized.substring(0, Math.min(50, normalized.length()));
            return "UNKNOWN";
        }
    }

    private String extractReasoningClassification(String jsonResponse) {
        // Try to extract category from reasoning field
        int reasoningIndex = jsonResponse.indexOf("\"reasoning\"");
        if (reasoningIndex == -1) return null;
        
        // Look for the classification keywords in the reasoning
        String responseUpper = jsonResponse.toUpperCase();
        int checkFromIndex = reasoningIndex;
        
        // Check if PHISHING, MALWARE, or NETWORK_ATTACK is mentioned in reasoning
        if (responseUpper.indexOf("PHISHING", checkFromIndex) > checkFromIndex && 
            responseUpper.indexOf("PHISHING", checkFromIndex) < checkFromIndex + 2000) {
            return "PHISHING";
        }
        if (responseUpper.indexOf("MALWARE", checkFromIndex) > checkFromIndex && 
            responseUpper.indexOf("MALWARE", checkFromIndex) < checkFromIndex + 2000) {
            return "MALWARE";
        }
        if (responseUpper.indexOf("NETWORK_ATTACK", checkFromIndex) > checkFromIndex && 
            responseUpper.indexOf("NETWORK_ATTACK", checkFromIndex) < checkFromIndex + 2000) {
            return "NETWORK_ATTACK";
        }
        
        return null;
    }

    private String extractJsonFieldValue(String json, int contentIndex) {
        // Find the colon after "content"
        int colonIndex = json.indexOf(":", contentIndex);
        if (colonIndex == -1) return null;

        // Skip whitespace and find opening quote
        int quoteIndex = colonIndex + 1;
        while (quoteIndex < json.length() && (json.charAt(quoteIndex) == ' ' || json.charAt(quoteIndex) == '\t' || json.charAt(quoteIndex) == '\n' || json.charAt(quoteIndex) == '\r')) {
            quoteIndex++;
        }

        if (quoteIndex >= json.length() || json.charAt(quoteIndex) != '"') {
            return null;
        }

        // Find closing quote (handling escaped quotes)
        int endQuoteIndex = quoteIndex + 1;
        while (endQuoteIndex < json.length()) {
            if (json.charAt(endQuoteIndex) == '"' && (endQuoteIndex == 0 || json.charAt(endQuoteIndex - 1) != '\\')) {
                break;
            }
            endQuoteIndex++;
        }

        if (endQuoteIndex >= json.length()) {
            return null;
        }

        // Extract the value between quotes
        return json.substring(quoteIndex + 1, endQuoteIndex);
    }

    private String extractErrorMessage(String jsonResponse) {
        // Try to extract "message" field from error response
        int msgIndex = jsonResponse.indexOf("\"message\"");
        if (msgIndex != -1) {
            String msg = extractJsonFieldValue(jsonResponse, msgIndex);
            if (msg != null && !msg.isEmpty()) {
                return msg.substring(0, Math.min(60, msg.length()));
            }
        }
        
        // Try to extract "error" field
        int errIndex = jsonResponse.indexOf("\"error\"");
        if (errIndex != -1) {
            int typeIndex = jsonResponse.indexOf("\"type\"", errIndex);
            if (typeIndex != -1) {
                String type = extractJsonFieldValue(jsonResponse, typeIndex);
                if (type != null && !type.isEmpty()) {
                    return type.substring(0, Math.min(60, type.length()));
                }
            }
        }
        
        return "Invalid request format";
    }
}
