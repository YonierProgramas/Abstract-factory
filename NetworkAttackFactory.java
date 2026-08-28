// Concrete Factory - Network Attack
public class NetworkAttackFactory implements CybersecurityFactory {
    @Override
    public Analyzer createAnalyzer() {
        return new Analyzer() {
            @Override
            public String analyze() {
                return "Analyzes suspicious connections, traffic patterns and unauthorized access attempts.";
            }
        };
    }

    @Override
    public ResponsePlan createResponsePlan() {
        return new ResponsePlan() {
            @Override
            public String createPlan() {
                return "Block suspicious traffic, isolate affected network segments and review firewall rules.";
            }
        };
    }

    @Override
    public Alert createAlert() {
        return new Alert() {
            @Override
            public String createAlert() {
                return "Suspicious network activity detected.";
            }
        };
    }
}
