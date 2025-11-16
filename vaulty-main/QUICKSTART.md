# 🚀 Quick Start Guide

## Step-by-Step Setup

### 1. Open Project in Android Studio

```bash
# Navigate to project directory
cd /home/vatsaly/AndroidStudioProjects/vautly

# Open in Android Studio
studio .
# Or manually: File > Open > Select vautly folder
```

### 2. Sync Gradle

Android Studio will automatically prompt to sync Gradle files. If not:
- Click the "Sync Project with Gradle Files" icon in the toolbar
- Or: File > Sync Project with Gradle Files

### 3. Wait for Dependencies

The first sync will download all required dependencies:
- Room Database libraries
- Navigation Compose
- Spring Security (for BCrypt)
- Compose BOM and related libraries

This may take a few minutes depending on your internet connection.

### 4. Build the Project

- Build > Make Project (or press Ctrl+F9 on Linux)
- Wait for "BUILD SUCCESSFUL" message

### 5. Run the App

**Option A: Using Emulator**
1. Tools > Device Manager
2. Create a new device or select existing one
3. Click ▶️ (Run) button
4. Select your emulator

**Option B: Using Physical Device**
1. Enable USB Debugging on your Android device
2. Connect device via USB
3. Click ▶️ (Run) button
4. Select your device

### 6. Test the App

#### First Time User - Registration
1. App opens to Login screen
2. Click "Don't have an account? Register"
3. Enter username: `testuser` (min 3 characters)
4. Enter password: `testpass123` (min 6 characters)
5. Confirm password: `testpass123`
6. Click "Register"
7. ✅ You're automatically logged in!

#### See Your Hashed Password
To verify passwords are stored as hashes:

```bash
# Connect via ADB
adb shell

# Access app's private storage
run-as com.example.vautly

# Navigate to database
cd databases

# Open database
sqlite3 vautly_database

# View users table
SELECT * FROM users;

# You'll see something like:
# 1|testuser|$2a$10$N9qo8uLOickgx2ZMRZoMye1J5YUsANzZ72z0QT7E4LYm8l.3P.K8K|1699459200000
#           ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
#           This is the HASHED password, NOT plain text!

# Exit
.quit
exit
```

#### Existing User - Login
1. Click Logout (if logged in)
2. Enter username: `testuser`
3. Enter password: `testpass123`
4. Click "Login"
5. ✅ Welcome back!

#### Test Security Features
1. **Wrong Password**: Try logging in with wrong password → Should fail
2. **Duplicate Username**: Try registering with same username → Should fail
3. **Short Password**: Try password less than 6 chars → Should fail
4. **Short Username**: Try username less than 3 chars → Should fail

## 🎯 What You Should See

### Login Screen
- Title: "Welcome to Vautly"
- Username field
- Password field (with show/hide toggle)
- Login button
- "Don't have an account? Register" link

### Register Screen
- Title: "Create Account"
- Username field (with hint: "At least 3 characters")
- Password field (with hint: "At least 6 characters")
- Confirm Password field
- Register button
- "Already have an account? Login" link

### Home Screen
- Welcome message
- User information card showing:
  - Username
  - User ID
  - Account creation date
- Security message: "🔒 Your password is securely stored as a hash!"
- Logout button

## 📝 Sample Test Data

Try these test accounts:

| Username | Password | Notes |
|----------|----------|-------|
| alice | secret123 | Test user 1 |
| bob | mypass456 | Test user 2 |
| charlie | test789 | Test user 3 |

## 🐛 Troubleshooting

### Problem: Build Fails
**Solution:**
- File > Invalidate Caches > Invalidate and Restart
- Clean project: Build > Clean Project
- Rebuild: Build > Rebuild Project

### Problem: Dependencies Not Downloading
**Solution:**
- Check internet connection
- File > Settings > Build, Execution, Deployment > Gradle
- Try different Gradle JDK version

### Problem: App Crashes on Launch
**Solution:**
- Check Logcat for error messages
- Verify minimum SDK (API 29) on device/emulator
- Uninstall and reinstall app

### Problem: Can't See Database
**Solution:**
- Make sure app is debuggable (it is by default in debug build)
- Use `run-as com.example.vautly` command
- Database is created only after first user registration

## 📱 Device Requirements

- **Minimum Android Version**: Android 10 (API 29)
- **Recommended**: Android 11 or higher
- **Storage**: ~50MB for app + data
- **Permissions**: None required (all data stored locally)

## 🔍 Verify Security

### Check 1: Password Hash Format
In the database, password hashes should:
- ✅ Be 60 characters long
- ✅ Start with "$2a$10$"
- ✅ Look like random characters
- ❌ NOT be readable plain text

### Check 2: Different Hashes for Same Password
Register two users with the same password:
```
User 1: username=alice, password=secret
User 2: username=bob, password=secret
```
Check database → Hashes should be DIFFERENT due to unique salts!

### Check 3: Login Verification
- Correct password → Login success ✅
- Wrong password → Login failure ❌
- Typo in password → Login failure ❌

## 🎉 Success Checklist

After completing this guide, you should have:

- ✅ Project built successfully
- ✅ App running on device/emulator
- ✅ Registered at least one user
- ✅ Logged in successfully
- ✅ Verified password is stored as hash
- ✅ Tested logout functionality

## 📚 Next Steps

Want to learn more? Check out:
- `README.md` - Complete project documentation
- `SECURITY.md` - Deep dive into password security
- `PROJECT_STRUCTURE.md` - Understanding the codebase

## 💡 Pro Tips

1. **Use Device File Explorer**: View > Tool Windows > Device File Explorer
   - Navigate to /data/data/com.example.vautly/databases/
   - Download and inspect database file

2. **View Logcat**: View > Tool Windows > Logcat
   - Filter by "Vautly" to see app logs
   - Useful for debugging

3. **Live Edit**: Compose allows live editing in some cases
   - Make UI changes and see them instantly (in some scenarios)

4. **Database Inspector**: View > Tool Windows > App Inspection > Database Inspector
   - View and query database in real-time (Android Studio Arctic Fox+)

## 🆘 Getting Help

If you encounter issues:
1. Check Android Studio's Logcat for error messages
2. Review `README.md` for detailed documentation
3. Verify all dependencies in `libs.versions.toml`
4. Ensure Gradle sync completed successfully

---

**Ready to start? Open Android Studio and let's build! 🚀**
