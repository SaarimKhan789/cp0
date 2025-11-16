# Project Structure and File Overview

## 📁 Complete File Structure

```
vautly/
├── app/
│   ├── build.gradle.kts                    # App-level Gradle configuration
│   └── src/main/
│       ├── AndroidManifest.xml             # App manifest configuration
│       ├── java/com/example/vautly/
│       │   ├── MainActivity.kt             # 🚪 App entry point
│       │   ├── VautlyApplication.kt        # Application class
│       │   │
│       │   ├── data/                       # 💾 Data Layer
│       │   │   ├── User.kt                 # User entity (database table)
│       │   │   ├── UserDao.kt              # Database operations interface
│       │   │   ├── AppDatabase.kt          # Room database configuration
│       │   │   └── UserRepository.kt       # Business logic & data operations
│       │   │
│       │   ├── viewmodel/                  # 🎯 ViewModel Layer
│       │   │   └── AuthViewModel.kt        # Authentication state management
│       │   │
│       │   ├── ui/                         # 🎨 UI Layer
│       │   │   ├── screens/
│       │   │   │   ├── LoginScreen.kt      # Login UI
│       │   │   │   ├── RegisterScreen.kt   # Registration UI
│       │   │   │   └── HomeScreen.kt       # Home/Dashboard UI
│       │   │   └── theme/                  # App theme
│       │   │       ├── Color.kt
│       │   │       ├── Theme.kt
│       │   │       └── Type.kt
│       │   │
│       │   ├── navigation/                 # 🧭 Navigation
│       │   │   ├── Screen.kt               # Screen route definitions
│       │   │   └── NavGraph.kt             # Navigation graph
│       │   │
│       │   └── util/                       # 🔧 Utilities
│       │       └── PasswordHasher.kt       # Password hashing with BCrypt
│       │
│       └── res/                            # Resources (strings, colors, etc.)
│
├── gradle/
│   └── libs.versions.toml                  # Dependency version catalog
│
├── build.gradle.kts                        # Project-level Gradle config
├── settings.gradle.kts                     # Gradle settings
├── README.md                               # 📖 Project documentation
└── SECURITY.md                             # 🔒 Security implementation details
```

## 🔄 Data Flow

### Registration Flow
```
User Input (RegisterScreen)
    ↓
AuthViewModel.register()
    ↓
UserRepository.registerUser()
    ↓
PasswordHasher.hashPassword()  ← BCrypt encryption happens here
    ↓
UserDao.insertUser()
    ↓
Room Database (SQLite)
    ↓
Auto-login → Navigate to HomeScreen
```

### Login Flow
```
User Input (LoginScreen)
    ↓
AuthViewModel.login()
    ↓
UserRepository.loginUser()
    ↓
UserDao.getUserByUsername()
    ↓
PasswordHasher.verifyPassword()  ← Password verification happens here
    ↓
Success → Navigate to HomeScreen
Failure → Show error message
```

## 📝 File Descriptions

### Core Files

#### `MainActivity.kt`
- Entry point of the app
- Initializes AuthViewModel
- Sets up navigation
- Configures app theme

#### `VautlyApplication.kt`
- Application class
- Logs database location for debugging
- Can be extended for app-wide initialization

### Data Layer (`data/`)

#### `User.kt`
- Room entity representing a user
- Fields: id, username, passwordHash, createdAt
- Defines database table structure
- Index on username for fast lookups

#### `UserDao.kt`
- Data Access Object (DAO)
- Defines database operations
- Methods: insertUser, getUserByUsername, usernameExists

#### `AppDatabase.kt`
- Room database configuration
- Singleton pattern implementation
- Database version management
- Provides DAO instances

#### `UserRepository.kt`
- Business logic layer
- Input validation
- Coordinates between ViewModel and DAO
- Handles password hashing
- Returns Result<T> for error handling

### ViewModel Layer (`viewmodel/`)

#### `AuthViewModel.kt`
- Manages authentication state
- Exposes StateFlows for UI observation
- Methods: register, login, logout
- Handles loading states and errors
- Lifecycle-aware (survives configuration changes)

### UI Layer (`ui/screens/`)

#### `LoginScreen.kt`
- Composable UI for login
- Username and password input fields
- Password visibility toggle
- Error message display
- Navigation to registration

#### `RegisterScreen.kt`
- Composable UI for registration
- Username, password, confirm password fields
- Real-time validation feedback
- Password match verification
- Navigation to login

#### `HomeScreen.kt`
- Composable UI for authenticated users
- Displays user information
- Shows account creation date
- Logout button

### Navigation (`navigation/`)

#### `Screen.kt`
- Sealed class defining app routes
- Routes: Login, Register, Home

#### `NavGraph.kt`
- Navigation graph setup
- Screen transitions
- Navigation state management
- Back stack handling

### Utilities (`util/`)

#### `PasswordHasher.kt`
- BCrypt password hashing
- Methods: hashPassword, verifyPassword
- Uses Spring Security's BCryptPasswordEncoder
- Thread-safe singleton implementation

## 🔧 Configuration Files

### `build.gradle.kts` (app)
- App configuration
- Dependencies
- Build types
- Kotlin options
- Compose configuration
- KSP plugin for Room

### `libs.versions.toml`
- Centralized dependency management
- Version catalog
- Libraries: Room, Navigation, Compose, Security
- Plugins: Android, Kotlin, KSP

## 🎯 Key Technologies

| Technology | Purpose | Version |
|------------|---------|---------|
| Kotlin | Programming language | 2.0.21 |
| Jetpack Compose | UI framework | Latest |
| Room | Database | 2.6.1 |
| Navigation Compose | Navigation | 2.7.5 |
| Spring Security Crypto | Password hashing | 6.1.5 |
| Coroutines | Async operations | Included with Kotlin |
| StateFlow | Reactive state | Included with Kotlin |

## 🔐 Security Components

### Password Hashing Pipeline
```
Plain Password → BCryptPasswordEncoder → Hashed Password
"mypass123"   →  [BCrypt Algorithm]   → "$2a$10$abcd..."
```

### Database Security
```
User Input → Validation → Hash → Store
                            ↓
                    NEVER stored as plain text
```

## 📱 User Journey

1. **First Launch** → Login Screen
2. **New User** → Click Register → Register Screen → Auto-login → Home Screen
3. **Existing User** → Login Screen → Enter credentials → Home Screen
4. **Logout** → Home Screen → Click Logout → Login Screen

## 🧪 Testing Points

To test the implementation:

1. **Registration**: Create new account
2. **Duplicate Username**: Try same username twice
3. **Login**: Use registered credentials
4. **Wrong Password**: Try incorrect password
5. **Database Check**: Verify password is hashed
6. **Persistence**: Close app and reopen
7. **Logout**: Clear session

## 🚀 Build & Run

### Using Android Studio
1. Open project in Android Studio
2. Sync Gradle files
3. Run on emulator or device

### Using Command Line
```bash
./gradlew clean build
./gradlew installDebug
```

## 📊 Database Schema

```sql
-- Users Table
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    passwordHash TEXT NOT NULL,
    createdAt INTEGER NOT NULL
);

-- Index for fast username lookups
CREATE UNIQUE INDEX index_users_username ON users(username);
```

## 🎨 UI Components

- **Material Design 3**: Modern, consistent design
- **Responsive Layouts**: Adapts to different screen sizes
- **Loading States**: Visual feedback during operations
- **Error Handling**: Clear error messages
- **Password Visibility**: Toggle for user convenience
- **Form Validation**: Real-time feedback

---

## Summary

This project implements a **production-ready authentication system** with:
- ✅ Secure password storage (BCrypt)
- ✅ Clean architecture (MVVM + Repository)
- ✅ Modern UI (Jetpack Compose)
- ✅ Persistent storage (Room Database)
- ✅ Proper error handling
- ✅ Input validation
- ✅ State management (ViewModel + StateFlow)

All code follows Android best practices and is ready for production use! 🚀
