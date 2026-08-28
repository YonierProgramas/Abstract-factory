# AI Cybersecurity Response Factory

A university project demonstrating the **Abstract Factory** design pattern integrated with real Artificial Intelligence through the Groq API.

## Case Study

An intelligent cybersecurity incident response system that combines AI classification with object-oriented design patterns. The system must decide which response strategy is appropriate based on AI analysis of security incidents.

## Objective

**Separate Concerns**: AI and Design Patterns

1. **AI Decision Layer**: Groq AI classifies the incident
2. **Design Pattern Layer**: Abstract Factory creates the response family

The AI does NOT create Java objects. It only classifies. The Abstract Factory pattern handles object creation.

## Architecture

```
User Input (Incident Description)
         ↓
Groq AI Classification
         ↓
Classification Result (PHISHING | MALWARE | NETWORK_ATTACK)
         ↓
Select Concrete Factory
         ↓
Abstract Factory creates:
  - Analyzer
  - ResponsePlan
  - Alert
         ↓
Display Response Family
```

## Design Pattern: Abstract Factory

### Abstract Products (Interfaces)
- `Analyzer` - Analyzes the specific type of incident
- `ResponsePlan` - Provides a response strategy
- `Alert` - Creates a security alert

### Abstract Factory Interface
- `CybersecurityFactory` - Creates the three products

### Concrete Factories (Families)
- `PhishingFactory` - Creates phishing response family
- `MalwareFactory` - Creates malware response family
- `NetworkAttackFactory` - Creates network attack response family

Each factory creates a cohesive family of related objects that work together.

## Artificial Intelligence Integration

**AIService.java** integrates the Groq API to classify cybersecurity incidents:

1. Sends the incident description to Groq
2. Groq AI classifies into: PHISHING, MALWARE, or NETWORK_ATTACK
3. Returns the classification to the Java application
4. Provides diagnostic error codes if classification fails

The AI acts as a decision-maker only. It does not instantiate Java objects.

## Technologies

- **Java** (JDK 11+)
- **Java Swing** - GUI
- **Java HttpClient** - API communication
- **Groq API** - Artificial Intelligence
- **Object-Oriented Programming** - Core principles
- **Design Patterns** - Abstract Factory

## Project Structure

All files are in the project root (no packages, no Maven):

```
Main.java                       // Application entry point
CybersecurityInterface.java     // Swing GUI
AIService.java                  // Groq API integration

Analyzer.java                   // Abstract product
ResponsePlan.java               // Abstract product
Alert.java                      // Abstract product
CybersecurityFactory.java       // Abstract factory

PhishingFactory.java            // Concrete factory (phishing family)
MalwareFactory.java             // Concrete factory (malware family)
NetworkAttackFactory.java       // Concrete factory (network attack family)

README.md                        // This file
.gitignore                       // Ignore compiled classes
```

## How It Works

1. User launches the application
2. User types or loads an example incident description
3. User clicks "Analyze Incident"
4. AIService sends the description to Groq AI
5. Groq returns a classification
6. CybersecurityInterface selects the matching Concrete Factory
7. Abstract Factory creates the complete product family:
   - Analyzer for the incident type
   - ResponsePlan for the incident type
   - Alert for the incident type
8. GUI displays the results with clear attribution to the factory

### Example Flow: Phishing

**Input**: "Several employees received suspicious emails asking them to enter their Microsoft 365 passwords."

**AI Classification**: PHISHING

**Factory Selection**: PhishingFactory

**Created Family**:
- Analyzer: "Analyzes suspicious emails, malicious links and credential requests."
- ResponsePlan: "Block malicious links, reset affected credentials and notify users."
- Alert: "Possible credential theft attempt detected."

## Requirements

- Windows environment variable: `GROQ_API_KEY` (Groq API key)
- Java JDK 11 or higher

## How to Compile

```bash
javac *.java
```

All Java files in the project root compile together.

## How to Run

```bash
java Main
```

The Swing GUI launches with the title "AI Cybersecurity Response Factory".

### Groq API Key Setup

**Windows PowerShell:**
```powershell
$env:GROQ_API_KEY = "your-key-here"
```

**Windows Command Prompt:**
```cmd
set GROQ_API_KEY=your-key-here
```

## Test Examples

### Test 1: Phishing
**Input**: "Several employees received suspicious emails asking them to click a link and enter their Microsoft 365 passwords."

**Expected Result**: PHISHING classification, PhishingFactory response family

### Test 2: Malware
**Input**: "Several computers suddenly started encrypting files and displaying ransom messages."

**Expected Result**: MALWARE classification, MalwareFactory response family

### Test 3: Network Attack
**Input**: "The firewall detected thousands of suspicious connections from unknown IP addresses."

**Expected Result**: NETWORK_ATTACK classification, NetworkAttackFactory response family

## Key Design Decisions

1. **Anonymous Inner Classes**: Concrete products are implemented as anonymous classes within factories to reduce file count and keep focus on the pattern.

2. **SwingWorker**: API calls run on a background thread to prevent GUI freezing.

3. **Error Codes**: AIService returns specific error codes (API_KEY_MISSING, HTTP_ERROR, CONNECTION_ERROR, UNKNOWN) for useful diagnostics.

4. **Clean Separation**: AI classification and object creation are completely separate concerns.

## Educational Value

This project demonstrates:
- How to integrate external AI services in Java
- Abstract Factory pattern in a real use case
- Proper separation of concerns
- Clean code organization
- Error handling and user feedback
- GUI design with Swing
- Multi-threaded API calls

The code is intentionally kept simple and academic, prioritizing clarity over complexity.
