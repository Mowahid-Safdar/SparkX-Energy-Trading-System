# SparkX – Decentralized Peer-to-Peer Energy Trading System

SparkX is a Java-based desktop application that simulates a decentralized peer-to-peer energy trading marketplace. It provides a platform where energy producers can manage their energy generation and publish offers, while energy consumers can explore available offers, purchase energy, and monitor their transactions.

Built with Java Swing, SparkX features dedicated buyer and seller dashboards, profile management, local data persistence, transaction management, and optional AI-powered assistance through the Groq API.

The project demonstrates object-oriented programming, application architecture, GUI development, file handling, data management, and external API integration in a desktop application.

---

## Features

### Seller Dashboard

- Register and log in as an energy seller.
- Configure and manage seller profiles.
- Select a built-in avatar or upload a personal profile picture.
- Generate and record daily energy production.
- Monitor generated, available, and reserved energy.
- Publish energy offers with custom quantities and prices.
- Manage published offers.
- View sales history and transaction records.
- Access AI-powered recommendations for offer quantities and pricing.
- Contact the platform support assistant.

### Buyer Dashboard

- Register and log in as an energy buyer.
- Configure and manage buyer profiles.
- Select a built-in avatar or upload a personal profile picture.
- Browse available energy offers.
- Review offer details and seller information.
- Purchase energy subject to available quantities and purchasing preferences.
- Track remaining energy demand and total spending.
- View transaction history.
- Access AI-powered purchasing recommendations.
- Contact the platform support assistant.

### Profile Management

- Dedicated profile sections for buyers and sellers.
- View participant information and account details.
- Update profile pictures using built-in avatars or personal images.
- Crop and adjust uploaded profile pictures.
- View role-specific profile and energy information.
- Manage participant accounts.

### Marketplace and Transaction Management

- Publish energy offers with individual quantities and prices.
- Maintain available and reserved energy quantities.
- Process purchases while respecting offer availability and buyer requirements.
- Record completed transactions.
- Track transaction information and trading history.
- Maintain separate buyer and seller activity through their respective dashboards.

### AI Energy Advisor

SparkX integrates the Groq API to provide optional AI-powered assistance.

**Seller AI Advisor**
- Recommends suitable quantities for energy offers.
- Suggests pricing based on seller and energy information.
- Validates recommendations against available energy and application constraints.

**Buyer AI Advisor**
- Helps buyers evaluate available marketplace offers.
- Provides purchasing recommendations based on buyer requirements.

AI recommendations are processed and validated by the application before being used in trading decisions.

### Platform Support

- Dedicated support interface for both buyers and sellers.
- Allows participants to ask general questions about the platform.
- Uses an AI-powered support service to assist with platform-related queries.

### Additional Application Features

- Dedicated registration and login interfaces.
- Role-based buyer and seller experiences.
- Local application data persistence.
- Activity logging.
- Centralized GUI theme and styling.
- Application menu bar and navigation.
- Runnable JAR distribution for launching the application independently of Eclipse.

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Core application development |
| Java Swing | Desktop graphical user interface |
| Groq API | AI-powered recommendations and support |
| Object-Oriented Programming | Application architecture and modeling |
| Java File Handling | Local data persistence |
| Git | Version control |
| GitHub | Source code hosting |
| Eclipse IDE | Development environment |

---

## Application Requirements

- Java Development Kit (JDK) 25 or a compatible Java 25 runtime.
- Windows, Linux, or macOS.
- Internet connection for AI-powered functionality only.

---

## Running the Application

### Option 1 – Run the Executable JAR

SparkX includes a runnable JAR file, allowing users to launch the application without opening Eclipse.

1. Open the GitHub repository.
2. Navigate to the `dist` directory.
3. Download `SparkX.jar`.
4. Install a compatible Java 25 runtime.
5. Open a terminal in the directory containing the downloaded JAR.
6. Execute:

```bash
java -jar SparkX.jar
```

The application will launch independently of the Eclipse development environment.

### Option 2 – Run Through Eclipse IDE

1. Clone or download the repository.
2. Open Eclipse IDE.
3. Select **File → Import → Existing Projects into Workspace**.
4. Browse to the downloaded project directory.
5. Import the project.
6. Locate `SparkXApp.java` inside `src/sparkX`.
7. Right-click the file.
8. Select **Run As → Java Application**.

---

## Configuring the AI Features

SparkX uses the Groq API for its AI-powered advisor and platform support functionality.

AI functionality is optional. The core marketplace and trading features can operate without an API key.

### Configuration Steps

1. Create an account through the [Groq Console](https://console.groq.com/).
2. Generate your own API key.
3. Locate `.env.example` in the project root.
4. Create a copy named `.env`.
5. Add your API key:

```env
GROQ_API_KEY=your_groq_api_key_here
```

6. Save the file and launch the application.

### Security Notes

- Never upload your `.env` file to GitHub.
- Never expose your API key in source code or public repositories.
- Each user must provide their own API key to access AI functionality.
- AI features require an active internet connection and a valid Groq API key.

---

## Project Structure

```text
Final_Project/
│
├── src/
│   └── sparkX/
│       │
│       ├── ai/
│       │   ├── GroqService.java
│       │   └── PlatformSupportService.java
│       │
│       ├── data/
│       │   └── MarketplaceData.java
│       │
│       ├── gui/
│       │   ├── BuyerDashboard.java
│       │   ├── SellerDashboard.java
│       │   ├── PlatformSupportPanel.java
│       │   ├── SparkXMenuBar.java
│       │   ├── SparkXTheme.java
│       │   └── ... other application screens
│       │
│       ├── model/
│       │   ├── Buyer.java
│       │   ├── Seller.java
│       │   ├── User.java
│       │   ├── EnergyOffer.java
│       │   ├── Transaction.java
│       │   └── ... supporting models and interfaces
│       │
│       ├── service/
│       │   └── TradingService.java
│       │
│       ├── util/
│       │   └── ActivityLogger.java
│       │
│       ├── resources/
│       │   └── avatars/
│       │
│       └── SparkXApp.java
│
├── dist/
│   └── SparkX.jar
│
├── sparkx-data/
│   └── avatars/
│
├── .env.example
├── .gitignore
└── README.md
```

*The structure above highlights the main application components. Additional supporting classes and resources are included in the source tree.*

---

## Data Storage

SparkX uses local file-based storage for application data.

The `sparkx-data/` directory stores application-generated data, including:

- Registered user information.
- Locally stored profile pictures.
- Application activity logs.
- Other application data maintained during usage.

Data is stored locally on the machine running the application. It is not automatically synchronized between different installations.

---

## Repository

**GitHub:** [SparkX – Decentralized Energy Trading System](https://github.com/Mowahid-Safdar/SparkX-Energy-Trading-System)

---

## Project Information

| Detail | Description |
|---|---|
| Project | SparkX – Decentralized Peer-to-Peer Energy Trading System |
| Language | Java |
| Interface | Java Swing |
| AI Integration | Groq API |
| Project Type | Academic Software Development Project |
| Development Environment | Eclipse IDE |

Developed to demonstrate object-oriented programming concepts, GUI development, application architecture, local data management, marketplace operations, and external AI API integration using Java Programming Language and OOP concepts.
