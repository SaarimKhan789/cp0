# Password Vault - User Guide

## 🎯 Quick Start

### 1. Register or Login
- **New users**: Register with a strong password (this becomes your master password)
- **Existing users**: Login with your credentials
- ⚠️ **Important**: Your login password is used to encrypt/decrypt all saved passwords

### 2. Access Password Vault
- From Home screen, click **"Open Password Vault"**
- Vault automatically initializes with your encryption key

### 3. Add Your First Password

Click the ➕ floating button and fill in:
- **Title** *: What is this for? (e.g., "Gmail", "Facebook")
- **Username/Email** *: Your username or email
- **Password** *: The password you want to save
- **Website**: Optional URL (e.g., https://gmail.com)
- **Notes**: Optional additional information

Click **"Save Password"** ✅

### 4. View Saved Passwords

- Tap any entry in the list to view details
- Click 👁️ icon to show/hide password
- Click 📋 icon to copy username or password

### 5. Edit or Delete

From entry detail screen:
- Click ✏️ (Edit) to modify
- Click 🗑️ (Delete) to remove

## 🔒 Security Features

### Your Passwords Are Safe

✅ **Encrypted Storage**: All passwords encrypted with AES-256  
✅ **Master Password**: Only you know your master password  
✅ **No Plain Text**: Passwords never stored unencrypted  
✅ **Session-Based**: Encryption key cleared when you logout  

### How It Works

1. **When you register**:
   - System generates unique encryption salt
   - Stored securely in your profile

2. **When you login**:
   - Your password derives an encryption key
   - Key stored in memory (not on disk)

3. **When you save a password**:
   - Password encrypted with your key
   - Only encrypted data stored in database

4. **When you logout**:
   - Encryption key cleared from memory
   - Must login again to access passwords

## 📋 Example Workflow

### Scenario: Saving Gmail Password

1. **Login** to Vautly with your account
2. **Navigate** to Password Vault
3. **Click** ➕ button
4. **Fill in**:
   ```
   Title: Gmail
   Username: myemail@gmail.com
   Password: my_secure_gmail_password
   Website: https://gmail.com
   Notes: Personal email account
   ```
5. **Click** "Save Password"
6. **Done!** ✅ Your Gmail password is now safely encrypted and stored

### Later: Retrieving Gmail Password

1. **Login** to Vautly
2. **Open** Password Vault
3. **Tap** "Gmail" entry
4. **Click** 👁️ to reveal password
5. **Click** 📋 to copy password to clipboard
6. **Paste** into Gmail login page

## 🎨 Screen Guide

### Home Screen
```
┌─────────────────────────────┐
│  Welcome!                   │
│                             │
│  ┌───────────────────────┐ │
│  │ User Information      │ │
│  │ Username: john        │ │
│  │ User ID: 1            │ │
│  │ Created: Nov 8, 2025  │ │
│  └───────────────────────┘ │
│                             │
│  ┌───────────────────────┐ │
│  │ Password Vault        │ │
│  │ Saved Passwords: 5    │ │
│  │ [Open Password Vault] │ │
│  └───────────────────────┘ │
│                             │
│  [Logout]                   │
└─────────────────────────────┘
```

### Vault List Screen
```
┌─────────────────────────────┐
│ ← Password Vault            │
├─────────────────────────────┤
│  ┌───────────────────────┐ │
│  │ Gmail                 │ │
│  │ myemail@gmail.com     │ │
│  │ https://gmail.com     │ │
│  │ Updated: Nov 8, 2025  │ │
│  └───────────────────────┘ │
│                             │
│  ┌───────────────────────┐ │
│  │ Facebook              │ │
│  │ john.doe@email.com    │ │
│  │ https://facebook.com  │ │
│  │ Updated: Nov 7, 2025  │ │
│  └───────────────────────┘ │
│                             │
│                          ➕ │
└─────────────────────────────┘
```

### Entry Detail Screen
```
┌─────────────────────────────┐
│ ← Password Details   ✏️ 🗑️ │
├─────────────────────────────┤
│  Title                      │
│  Gmail                      │
│                             │
│  Username/Email         📋  │
│  myemail@gmail.com          │
│                             │
│  Password            👁️ 📋  │
│  ••••••••                   │
│                             │
│  Website                    │
│  https://gmail.com          │
│                             │
│  Notes                      │
│  Personal email account     │
│                             │
│  Created: Nov 8, 2025 10:30 │
│  Updated: Nov 8, 2025 10:30 │
│                             │
│  🔒 This password is        │
│     encrypted in database   │
└─────────────────────────────┘
```

## 💡 Tips & Best Practices

### Password Security
- ✅ Use unique passwords for each service
- ✅ Use strong master password (min 10 characters)
- ✅ Mix uppercase, lowercase, numbers, symbols
- ✅ Don't share your master password
- ✅ Logout when done

### Using the Vault
- 📝 Add website URLs for easy reference
- 📝 Use notes for security questions/hints
- 📝 Update passwords regularly
- 📝 Delete old/unused entries
- 📝 Organize with clear titles

### Master Password
- ⚠️ **Remember it!** Cannot be recovered if forgotten
- ⚠️ It protects all your saved passwords
- ⚠️ Don't write it down in plain text
- ✅ Use a memorable passphrase
- ✅ Example: "Coffee!Morning@2025#Home"

## ❓ FAQ

### Q: What happens if I forget my master password?
**A**: Unfortunately, all your saved passwords will be inaccessible. The encryption is designed so that without the master password, decryption is impossible. **Always remember your master password!**

### Q: Can I change my master password?
**A**: Currently not supported. This would require re-encrypting all passwords with a new key (potential future feature).

### Q: Are my passwords safe if my phone is stolen?
**A**: Yes, as long as:
1. Your phone is locked (PIN/password/biometric)
2. Thief doesn't know your Vautly master password
3. You logout from Vautly when not in use

### Q: Can someone see my passwords in the database?
**A**: No. Even with direct database access, all passwords are encrypted. Without your master password, they cannot be decrypted.

### Q: How strong is the encryption?
**A**: Military-grade AES-256 encryption, same standard used by banks and governments.

### Q: Where are my passwords stored?
**A**: Locally on your device in an encrypted SQLite database. They never leave your phone.

### Q: What happens when I logout?
**A**: The encryption key is cleared from memory. You must login again to access passwords.

## 🔄 Common Tasks

### Copy Password to Clipboard
1. Open vault
2. Tap entry
3. Click 📋 next to password
4. Notification: "Password copied"
5. Paste in target app

### Update a Password
1. Open vault
2. Tap entry
3. Click ✏️ (Edit)
4. Change password field
5. Click "Update Password"

### Delete an Entry
1. Open vault
2. Tap entry
3. Click 🗑️ (Delete)
4. Confirm deletion
5. Entry removed permanently

### Search for Entry
- Scroll through list
- Look for title/website
- (Future: Search functionality)

## 📱 Screenshots

### Empty Vault
When you first open the vault:
```
        🔐
No passwords saved yet
Tap the + button to add your first password
```

### With Entries
```
┌─────────────────────────┐
│ Gmail                   │
│ myemail@gmail.com       │
│ https://gmail.com       │
└─────────────────────────┘

┌─────────────────────────┐
│ Facebook                │
│ john.doe@email.com      │
│ https://facebook.com    │
└─────────────────────────┘
```

## ⚠️ Important Notes

1. **Backup**: Database is local only. Consider manually backing up important passwords elsewhere (securely).

2. **Master Password**: This is your encryption key. If lost, there's no recovery option.

3. **Session Security**: Always logout when done, especially on shared devices.

4. **Updates**: Keep the app updated for security patches.

5. **Clipboard**: Clear clipboard after pasting sensitive data.

## 🎉 You're All Set!

Your passwords are now protected with enterprise-grade encryption. Enjoy secure, convenient access to all your credentials!

---

**Remember**: 🔒 Security is only as strong as your master password. Choose wisely! 💪
