<div align="center">

# 💰 MoneyMate
### Your Smart Personal Finance & Expense Tracker Companion

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-success?style=for-the-badge)]()
[![Database](https://img.shields.io/badge/Database-Room%20%26%20Retrofit-orange?style=for-the-badge)]()

**MoneyMate** is a modern, full-stack Android application built with **Kotlin** and **Jetpack Compose** to help students and young adults take complete control of their personal finances. It simplifies tracking daily cashflow, logging income and expenses, managing savings goals, and visualizing spending patterns through interactive analytics.

**Developed by:** Moaz Abdelrahman Abdelwahed Elkersh & Ahmed Ashraf Abdelhaq El-Shennawy  
**Supervised by:** TA Maryam Shaker

</div>

---

## 👨‍💻 Team Members & Supervision

| Role | Name |
| :--- | :--- |
| **Android Developer** | **Moaz Abdelrahman Abdelwahed Elkersh** |
| **Android Developer** | **Ahmed Ashraf Abdelhaq El-Shennawy** |
| **Teaching Assistant (Supervisor)** | **TA Maryam Shaker** |
| **Institution** | Misr Higher Institute for Commerce and Computers — *Mobile Application Development Course* |

---

## 🎯 Problem & Solution

* **The Problem:** Many students and young adults struggle to monitor daily expenses, organize multiple income streams, and maintain consistent saving habits due to scattered notes or overly complicated financial tools.
* **Our Solution:** **MoneyMate** centralizes personal finance management into one clean, intuitive mobile experience—enabling users to record transactions in seconds, monitor custom savings targets dynamically, and make smarter financial decisions through visual charts.

---

## 📱 App Screens & UI Showcase

| 1. Home Dashboard | 2. Add Income Screen |
| :---: | :---: |
| <img src="(1%20-%20Home%20Dashboard).png" width="400" alt="Home Dashboard"/> | <img src="(2%20-%20Add%20Income%20Screen).png" width="400" alt="Add Income Screen"/> |
| **Financial Overview & Cashflow:** Displays total balance, monthly **Income vs. Expenses** summary, a 6-month **Money Cashflow** comparative line chart, and wealth-growth insights. | **Streamlined Income Logging:** Dedicated form to record new income entries by specifying the project/source name, client, amount, payment status (*Pending, Paid, Overdue*), date, and payment method. |

| 3. Add Expense Screen | 4. Savings Goals Screen |
| :---: | :---: |
| <img src="(3%20-%20Add%20Expense%20Screen).png" width="400" alt="Add Expense Screen"/> | <img src="(4%20-%20Savings%20Goals%20Screen).png" width="400" alt="Savings Goals Screen"/> |
| **Categorized Expense Tracking:** Logs expenses across categories (*Food & Groceries, Housing, Utilities, Transportation, Healthcare*) with a total breakdown donut chart and searchable/filterable transaction history. | **Goal & Progress Management:** Tracks personalized savings targets (*Vacation, Education, New Laptop, Events*) with saved amounts and visual percentage progress bars alongside spending breakdowns. |

---

## ✨ Core Features

* **📊 Real-Time Cashflow Dashboard:** Instant summary of total balance, monthly income, total expenses, and 6-month cashflow trends.
* **💸 Smart Income & Expense Logging:** Structured input forms with validation to categorize transactions, select payment methods, and search/filter historical records.
* **🎯 Visual Savings Goals:** Create multiple custom savings goals and monitor completion percentages in real time via visual progress bars.
* **📈 Interactive Financial Analytics:** Clean donut charts and multi-series line graphs illustrating spending distribution and income-to-expense ratios.
* **🔐 Hybrid Local & Cloud Sync:** Combines **Retrofit REST API** (`MoneyMateApiService`) and secure session management (`TokenManager`) with **Room Database** local caching for reliable offline access.
* **🧭 Seamless Bottom Navigation:** Fast, single-handed navigation across all core screens via a persistent Bottom Navigation Bar.

---

## 🛠️ Tech Stack & Course Concepts

* **Language:** Kotlin
* **UI Framework:** Jetpack Compose (Material Design 3)
* **Architecture:** MVVM (Model-View-ViewModel) with Repository Pattern
* **Networking:** Retrofit & REST API (`MoneyMateApiService`)
* **Local Persistence:** Room Database (`MoneyMateDatabase`, `TransactionDao`, `GoalDao`) & `TokenManager`
* **Asynchronous Processing:** Kotlin Coroutines & `StateFlow`
* **Navigation & UI Components:** Jetpack Navigation Compose, `LazyColumn`, Custom Charts, Form Validation, and Dialogs

---

## 🏗️ Project Architecture

```text
com.moneymate.app/
├── data/
│   ├── local/
│   │   ├── Daos.kt                 # TransactionDao & GoalDao queries
│   │   ├── Entities.kt             # Room database table entities
│   │   ├── MoneyMateDatabase.kt    # Room database configuration
│   │   └── TokenManager.kt         # Secure auth token persistence
│   ├── remote/
│   │   ├── ApiModels.kt            # Request & response DTOs
│   │   ├── MoneyMateApiService.kt  # Retrofit API endpoints (Auth, Dashboard, Transactions)
│   │   └── RetrofitClient.kt       # Retrofit instance & BASE_URL configuration
│   └── repository/                 # Single source of truth bridging local & remote data
├── ui/                             # Jetpack Compose screens, components, navigation & theme
├── MainActivity.kt                 # Main entry point & navigation host
└── MoneyMateApplication.kt         # Application class for app-wide initialization
