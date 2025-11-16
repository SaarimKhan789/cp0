# Vautly Multi-Type Vault Implementation

## Overview
Extended the Vautly password manager app to support multiple types of sensitive information:
- 🔑 **Passwords** (username, password, website, email)
- 💳 **Credit Cards** (cardholder, card number, expiry, CVV, billing address)
- 🪪 **ID Documents** (passport, driver's license, national ID, etc.)

## Architecture Changes

### Database Layer
- **New Entity**: `VaultEntry.kt` - Unified entity for all entry types
  - Uses `EntryType` enum (PASSWORD, CREDIT_CARD, ID_DOCUMENT)
  - Stores type-specific data as encrypted JSON in `encryptedData` field
  - Foreign key to User table for multi-user support

- **New DAO**: `VaultEntryDao.kt` - Data access for all entry types
  - Methods: insert, getAll, getById, delete, getCountsByType, toggleFavorite

- **Database Version**: Upgraded to version 4
  - Added `vault_entries` table
  - Added `TypeConverter` for EntryType enum

### Data Models
- **PasswordData**: username, password, website, email
- **CreditCardData**: cardholderName, cardNumber, expiryMonth, expiryYear, cvv, cardType, billingAddress
- **IdDocumentData**: documentType, documentNumber, fullName, dateOfBirth, issueDate, expiryDate, issuingCountry, issuingAuthority

- **DecryptedVaultEntry**: Sealed class with type-specific subclasses
  - PasswordEntry
  - CreditCardEntry
  - IdDocumentEntry

### Repository Layer
- **UnifiedVaultRepository.kt**: Handles encryption/decryption for all entry types
  - `addPasswordEntry()` - Encrypts and stores password entries
  - `addCreditCardEntry()` - Encrypts and stores credit card entries
  - `addIdDocumentEntry()` - Encrypts and stores ID document entries
  - `getAllEntries()` - Retrieves and decrypts all entries
  - `getEntryCounts()` - Returns statistics for each entry type
  - Uses same AES-256-CBC encryption as legacy password vault

### Utilities
- **JsonConverter.kt**: Serialization/deserialization for type-specific data
  - Converts data models to/from JSON strings
  - Used before encryption and after decryption

- **Converters.kt**: Room TypeConverter for EntryType enum

### ViewModel Layer
- **UnifiedVaultViewModel.kt**: State management for multi-type vault
  - `initializeVault()` - Sets up encryption key
  - `addPasswordEntry()` - Adds encrypted password
  - `addCreditCardEntry()` - Adds encrypted credit card
  - `addIdDocumentEntry()` - Adds encrypted ID document
  - `entryStats` - Flow of EntryStats (counts per type)
  - `decryptedEntries` - Flow of all decrypted entries
  - `clearVault()` - Clears state on logout

- **EntryStats**: Data class tracking counts
  - passwords: Int
  - creditCards: Int
  - ids: Int
  - total: Int (computed)

### UI Layer

#### Screens Created
1. **AddCreditCardScreen.kt**
   - Form fields: title, cardholder name, card number, expiry (month/year), CVV
   - Card type dropdown (Visa, MasterCard, Amex, Discover, Other)
   - Optional billing address and notes
   - Input validation (card number length, CVV length, expiry format)

2. **AddIdDocumentScreen.kt**
   - Form fields: title, document type, document number, full name
   - Optional: date of birth, issue date, expiry date, issuing authority, country
   - Document type dropdown (Passport, Driver's License, National ID, SSN, Birth Certificate, Other)
   - Input validation (required fields)

3. **UnifiedVaultListScreen.kt**
   - Filter chips for all entry types
   - Shows counts for each type
   - Different card layouts based on entry type
   - FloatingActionButton with dropdown menu for adding entries
   - Empty state when no entries

#### Screens Updated
1. **HomeScreen.kt**
   - Displays statistics for all three entry types with icons
   - "Open Secure Vault" button navigates to UnifiedVaultListScreen
   - Clears both old and new vault on logout

### Navigation
- **New Routes**:
  - `Screen.AddCreditCard` - Add credit card form
  - `Screen.AddIdDocument` - Add ID document form
  - `Screen.UnifiedVaultList` - Main vault list showing all entries

- **NavGraph Updates**:
  - Added UnifiedVaultViewModel parameter
  - Initializes unified vault on login (alongside legacy vault)
  - Routes to new screens with proper back navigation

## Security Features
- **AES-256-CBC Encryption**: All entry data encrypted before storage
- **PBKDF2 Key Derivation**: 10,000 iterations from master password
- **Per-User Encryption**: Each user has unique encryption key
- **JSON Serialization**: Type-specific data converted to JSON before encryption
- **No Plain Text Storage**: All sensitive data encrypted in database

## Data Flow
1. User enters data in form (AddCreditCardScreen or AddIdDocumentScreen)
2. ViewModel validates and creates data model (CreditCardData or IdDocumentData)
3. JsonConverter serializes data to JSON string
4. UnifiedVaultRepository encrypts JSON with AES-256
5. Encrypted data stored in `vault_entries` table with entry type
6. On retrieval: decrypt → deserialize JSON → display in UI

## Backwards Compatibility
- Legacy `password_entries` table still exists
- VaultViewModel continues to work for old password entries
- New entries use unified vault system
- Both vaults initialized on login
- Migration path available if needed

## Testing Checklist
- [ ] Add password entry (legacy system)
- [ ] Add credit card entry (new system)
- [ ] Add ID document entry (new system)
- [ ] View all entries in unified vault list
- [ ] Filter entries by type
- [ ] Statistics display correctly on home screen
- [ ] Encryption/decryption works for all types
- [ ] Navigation between screens works
- [ ] Logout clears both vaults
- [ ] Re-login restores encrypted data
- [ ] Multiple users have separate vaults

## Files Created
```
app/src/main/java/com/example/vautly/
├── data/
│   ├── model/
│   │   ├── VaultEntry.kt                  # Unified entity
│   │   ├── DecryptedVaultEntry.kt         # Type-specific models (in VaultEntry.kt)
│   │   ├── EntryType.kt                   # Enum (in VaultEntry.kt)
│   │   └── EntryStats.kt                  # Statistics model (in VaultEntry.kt)
│   ├── dao/
│   │   └── VaultEntryDao.kt               # Data access
│   ├── repository/
│   │   └── UnifiedVaultRepository.kt      # Business logic
│   └── util/
│       ├── Converters.kt                  # Room converters
│       └── JsonConverter.kt               # JSON serialization
├── viewmodel/
│   └── UnifiedVaultViewModel.kt           # State management
└── ui/screens/
    ├── AddCreditCardScreen.kt             # Credit card form
    ├── AddIdDocumentScreen.kt             # ID document form
    └── UnifiedVaultListScreen.kt          # Vault list with filters
```

## Files Modified
```
app/src/main/java/com/example/vautly/
├── data/
│   └── AppDatabase.kt                     # Version 4, added VaultEntry
├── navigation/
│   ├── Screen.kt                          # New routes
│   └── NavGraph.kt                        # New composables
├── ui/screens/
│   └── HomeScreen.kt                      # Statistics display
└── MainActivity.kt                        # UnifiedVaultViewModel instance
```

## Next Steps (Future Enhancements)
1. Detail screens for viewing/editing credit cards and IDs
2. Copy to clipboard functionality for sensitive fields
3. Password strength indicator for password entries
4. Card number masking with reveal button
5. Export vault data (encrypted)
6. Import vault data
7. Favorite/star entries
8. Search and sort functionality
9. Categories for organizing entries
10. Secure notes entry type
11. Auto-logout after inactivity
12. Biometric authentication option
13. Password generator for new entries
14. Expiry date warnings for cards and IDs
15. Attachment support (photos of documents)

## Notes
- All three entry types use the same encryption key per user
- JSON format allows for easy extension of fields in future
- Flexible architecture supports adding new entry types easily
- UI designed with Material Design 3 principles
- Fully reactive with Kotlin Flow
- Follows MVVM architecture pattern
