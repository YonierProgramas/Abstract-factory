// Concrete Factory - Phishing
public class PhishingFactory implements CybersecurityFactory {
    @Override
    public Analyzer createAnalyzer() {
        return new Analyzer() {
            @Override
            public String analyze() {
                return "Analyzes suspicious emails, malicious links and credential requests.";
            }
        };
    }

    @Override
    public ResponsePlan createResponsePlan() {
        return new ResponsePlan() {
            @Override
            public String createPlan() {
                return "Block malicious links, reset affected credentials and notify users.";
            }
        };
    }

    @Override
    public Alert createAlert() {
        return new Alert() {
            @Override
            public String createAlert() {
                return "Possible credential theft attempt detected.";
            }
        };
    }
}
