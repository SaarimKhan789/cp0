# Vautly - Secure Login System

A secure Android authentication system with username/password login, built with Jetpack Compose and Room Database.

## 🔐 Security Features

- **Password Hashing**: Passwords are never stored as plain text. Uses BCrypt hashing algorithm with salt
- **Persistent Storage**: User data stored securely in local Room database
- **Input Validation**: Username and password validation with minimum length requirements
- **Secure Authentication**: Password verification using constant-time comparison

## 🏗️ Architecture

The app follows Clean Architecture principles with MVVM pattern:

```
app/
├── data/
│   ├── User.kt              # User entity
│   ├── UserDao.kt           # Database access object
│   ├── AppDatabase.kt       # Room database configuration
│   └── UserRepository.kt    # Data repository with business logic
├── viewmodel/
│   └── AuthViewModel.kt     # Authentication ViewModel
├── ui/
│   └── screens/
│       ├── LoginScreen.kt   # Login UI
│       ├── RegisterScreen.kt # Registration UI
│       └── HomeScreen.kt    # Home/Dashboard UI
├── navigation/
│   ├── Screen.kt            # Screen routes
│   └── NavGraph.kt          # Navigation graph
├── util/
│   └── PasswordHasher.kt    # Password hashing utility
└── MainActivity.kt          # Entry point
```

## 🚀 Features

### 1. User Registration
- Username validation (minimum 3 characters)
- Password validation (minimum 6 characters)
- Password confirmation check
- Duplicate username prevention
- Automatic login after successful registration

### 2. User Login
- Secure password verification
- Error handling with user-friendly messages
- Loading states during authentication

### 3. User Session
- Displays logged-in user information
- Shows account creation date
- Secure logout functionality

## 🛠️ Technologies Used

- **Kotlin**: Primary programming language
- **Jetpack Compose**: Modern UI toolkit
- **Room Database**: Local data persistence
- **ViewModel & StateFlow**: State management
- **Navigation Compose**: App navigation
- **BCrypt (Spring Security)**: Password hashing
- **Coroutines**: Asynchronous operations

## 📦 Dependencies

Key dependencies added to the project:

```kotlin
// Room Database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// Navigation
implementation("androidx.navigation:navigation-compose:2.7.5")

// ViewModel
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")

// Password Hashing
implementation("org.springframework.security:spring-security-crypto:6.1.5")
implementation("commons-logging:commons-logging:1.2")
```

## 🔧 Setup Instructions

### Prerequisites
- Android Studio (latest version recommended)
- JDK 11 or higher
- Android SDK with API level 29 or higher

### Building the Project

1. **Open in Android Studio**:
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the project directory

2. **Sync Gradle**:
   - Android Studio should automatically sync Gradle files
   - If not, click "Sync Project with Gradle Files" in the toolbar

3. **Build the project**:
   - Build > Make Project (Ctrl+F9 / Cmd+F9)

4. **Run the app**:
   - Connect an Android device or start an emulator
   - Click Run (Shift+F10 / Ctrl+R)

### Manual Build (Command Line)

If you prefer to build from the command line:

```bash
# Make sure JAVA_HOME is set
export JAVA_HOME=/path/to/your/jdk

# Clean and build
./gradlew clean build

# Install on connected device
./gradlew installDebug
```

## 📱 Usage

### First Time Users
1. Launch the app
2. Click "Don't have an account? Register"
3. Enter a username (min 3 characters)
4. Enter a password (min 6 characters)
5. Confirm your password
6. Click "Register"
7. You'll be automatically logged in

### Existing Users
1. Launch the app
2. Enter your username
3. Enter your password
4. Click "Login"

### Home Screen
- View your user information
- See your account creation date
- Logout when finished

## 🔒 Security Details

### Password Hashing
The app uses BCrypt with the following characteristics:
- **Algorithm**: BCrypt (Blowfish-based)
- **Rounds**: 10 (default in BCryptPasswordEncoder)
- **Salt**: Automatically generated per password
- **Output**: 60-character hash string

Example of stored hash:
```
$2a$10$N9qo8uLOickgx2ZMRZoMye1J5YUsANzZ72z0QT7E4LYm8l.3P.K8K
```

### Database Security
- User passwords are **never** stored in plain text
- Each password gets a unique salt
- Password verification uses constant-time comparison
- Database is stored locally on the device

## 🎨 UI/UX Features

- Material Design 3 components
- Password visibility toggle
- Form validation with real-time feedback
- Loading indicators during async operations
- Error messages for better user guidance
- Responsive layout

## 🧪 Testing

To test the security features:

1. **Register a user** and check the database:
   ```bash
   adb shell
   run-as com.example.vautly
   cat databases/vautly_database
   ```
   You'll see the password is stored as a hash, not plain text.

2. **Try duplicate registration**: Attempt to register with the same username - should fail

3. **Test wrong password**: Try logging in with incorrect credentials - should fail

4. **Test persistence**: Close and reopen the app - user data persists

## 📝 Notes

- The app requires Android API level 29 (Android 10) or higher
- All authentication operations run on background threads (IO dispatcher)
- The database is created on first app launch
- User sessions are managed in memory (not persisted across app restarts)

## 🤝 Contributing

To extend this project:
- Add "Remember Me" functionality using DataStore or SharedPreferences
- Implement biometric authentication
- Add password reset functionality
- Implement session tokens
- Add email field and verification

## 📄 License

This project is for educational purposes.

---

**Built with ❤️ using Jetpack Compose**
