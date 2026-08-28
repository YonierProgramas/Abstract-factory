// Abstract Factory
public interface CybersecurityFactory {
    Analyzer createAnalyzer();
    ResponsePlan createResponsePlan();
    Alert createAlert();
}
