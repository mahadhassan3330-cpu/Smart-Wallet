# 💳 Smart Wallet – Personal Finance & Expense Tracker (Firebase Edition)
An Android application built using **Java and XML** fulfilling all requirements for **Assignment 2** and **Assignment 3**, connected to **Firebase Realtime Database** as a Cloud Database source.

---

## 📱 Features & Highlights

### 🔒 Assignment 2 Requirements
1. **Splash Screen**: Animated logo and app branding with automated delayed transition to Login.
2. **Login Screen**: Supports email & password input controls, input validation, and explicit navigation to Register / Forgot Password / Dashboard.
3. **Register Screen**: Validates full name, email format, password strength ($\ge 6$ characters), and password confirmation matching.
4. **Forgot Password Screen**: Email validation initiating a simulated password recovery flow.
5. **Reset Password Screen**: New password setup with validation and confirmation.
6. **Dashboard Screen**: Displays module cards in a `GridLayout`, user's financial balance summary, and recent activity.
7. **Profile Screen**: User details display with a dedicated **Logout** option.
8. **Layout Demonstrations**:
   - `LinearLayout`: Stacked forms and profile details.
   - `GridLayout`: Dashboard quick module cards.
   - `ConstraintLayout`: Responsive login, registration, splash, and transaction item views.
9. **Resources**: Default & Night-mode (`values-night/colors.xml`, `values-night/themes.xml`) colors and styles.

---

### 🚀 Assignment 3 Requirements (Extensions)
1. **Adapters & Data Display**:
   - Custom `TransactionAdapter` for `RecyclerView` displaying expense/income items with category icons, title, date, and color-coded amounts.
2. **Data Source Integration**:
   - **Cloud Database (Firebase Realtime Database)** integrated via `FirebaseHelper.java` and Google Services (`google-services.json`).
   - Real-time listeners (`ValueEventListener`) auto-syncing transactions, balances, and analytics across screens.
3. **Menus**:
   - **Options Menu**: App-bar actions including Search (`SearchView`), Refresh, Settings, and About.
   - **Context Menu**: Triggered on long-pressing any transaction item (*Edit, Delete, View Details*).
   - **Popup Menu**: Triggered via overflow icon on individual items (*Quick Edit, Delete, Share*).
4. **Navigation Components**:
   - **Tab Navigation**: `TabLayout` + `ViewPager2` separating transactions into *[All | Income | Expenses]*.
   - **Navigation Drawer**: `DrawerLayout` + `NavigationView` with custom header providing navigation across *Dashboard, Transactions, Analytics, Profile, and Logout*.

---

## 📁 Project Structure

```text
app/src/main/
├── java/com/example/smartwallet/
│   ├── MainActivity.java                # Navigation Drawer & Options Menu host
│   ├── SplashActivity.java              # Splash Screen
│   ├── LoginActivity.java               # Authentication Screen
│   ├── RegisterActivity.java            # Account Registration
│   ├── ForgotPasswordActivity.java      # Recovery Email Screen
│   ├── ResetPasswordActivity.java       # Password Reset
│   ├── ProfileActivity.java             # User Profile & Logout
│   ├── AddExpenseActivity.java          # Add/Edit Transaction Form
│   ├── DashboardFragment.java           # Dashboard Grid & Financial Summary
│   ├── TransactionsFragment.java        # Tab Navigation Host
│   ├── TabTransactionFragment.java     # RecyclerView list per tab
│   ├── AnalyticsFragment.java           # Spending overview
│   ├── FirebaseHelper.java              # Firebase Realtime Database Helper
│   ├── TransactionModel.java            # Data Model with Firebase Key
│   ├── TransactionAdapter.java          # Custom RecyclerView Adapter
│   └── TransactionPagerAdapter.java    # ViewPager2 Adapter for Tabs
└── res/
    ├── drawable/                        # Vector icons (ic_wallet, ic_add, etc.)
    ├── layout/                          # Layout XMLs (LinearLayout, GridLayout, ConstraintLayout)
    ├── menu/                            # Options, Drawer, Context & Popup Menus
    ├── values/                          # strings.xml, colors.xml, arrays.xml, themes.xml
    └── values-night/                    # Night-mode colors.xml and themes.xml
```

---

## 🛠️ Tech Stack & Requirements
- **Language**: Java 8
- **UI Framework**: Native Android XML Layouts & Material Components 3
- **Cloud Database**: Firebase Realtime Database (`com.google.firebase:firebase-database`)
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
