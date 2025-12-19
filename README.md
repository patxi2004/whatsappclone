# WhatsApp Clone Android App

A WhatsApp-like Android application built with Kotlin that features an intelligent auto-response system, contact customization, and modern Android architecture.

## 🚀 Features

### Core Features
- **Auto-Response System**: Pre-loaded answers triggered by keywords in messages
- **Contact Customization**: Custom names, numbers, and profile pictures for each contact
- **Contact-Specific Responses**: Different auto-responses for different contacts
- **Real-time Chat**: WhatsApp-like chat interface with message bubbles
- **Modern UI**: Material Design 3 components with WhatsApp color scheme

### Technical Features
- **Room Database**: Local SQLite database for data persistence
- **MVVM Architecture**: Modern Android architecture with ViewModels and LiveData
- **Kotlin Coroutines**: Asynchronous programming for smooth UI
- **RecyclerView**: Efficient list display with DiffUtil
- **Data Binding**: Seamless UI data binding
- **Image Loading**: Glide integration for profile pictures

## 📱 Screenshots

The app includes:
- **Contact List**: Overview of all contacts with last message times
- **Chat Interface**: WhatsApp-style message bubbles (sent/received)
- **Contact Editor**: Add/edit contact information and profile pictures
- **Auto-Response Settings**: Manage keywords and responses

## 🏗️ Architecture

### Database Schema
- **Contact**: Store contact information (name, phone, profile picture)
- **Message**: Store chat messages with timestamps and types
- **AutoResponse**: Store keyword-response pairs with contact associations

### Key Components
- **Repository Pattern**: Centralized data access layer
- **ViewModels**: UI-related data holders with lifecycle awareness
- **Room Database**: Type-safe SQLite database access
- **Adapters**: RecyclerView adapters with DiffUtil for efficient updates

## 🔧 Setup Instructions

### Prerequisites
- Android Studio Arctic Fox (2020.3.1) or later
- Android SDK 24 or higher
- Kotlin 1.9.10

### Installation
1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd whatsclone
   ```

2. Open the project in Android Studio

3. Sync the project with Gradle files

4. Run the app on an emulator or physical device

### Build Commands
```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Run tests
./gradlew test
```

## 🎯 How to Use

### Adding Contacts
1. Tap the "+" FAB on the main screen
2. Enter contact name and phone number
3. Optionally add a profile picture
4. Save the contact

### Setting Up Auto-Responses
1. Access the menu → "Auto Responses"
2. Tap the "+" FAB to add a new response
3. Enter a keyword (e.g., "hello", "thanks")
4. Enter the response message
5. Enable/disable as needed

### Chatting
1. Tap on any contact from the main list
2. Type and send messages
3. Auto-responses will trigger based on keywords
4. Auto-responses are marked with an indicator

## 🔄 Auto-Response System

The app features an intelligent auto-response system:

- **Keyword Matching**: Case-insensitive keyword detection in messages
- **Contact-Specific**: Different responses for different contacts
- **Global Responses**: Default responses for all contacts
- **Priority System**: Contact-specific responses take priority over global ones
- **Realistic Timing**: Simulated typing delays for natural feel

### Example Auto-Responses
- Keyword: "hello" → Response: "Hi there! How can I help you?"
- Keyword: "thanks" → Response: "You're welcome! 😊"
- Keyword: "busy" → Response: "I'm currently busy, I'll get back to you soon!"

## 🛠️ Development

### Project Structure
```
app/src/main/java/com/whatsclone/app/
├── data/
│   ├── entity/          # Room entities
│   ├── dao/             # Data access objects  
│   ├── database/        # Room database
│   └── repository/      # Repository pattern
├── ui/
│   ├── adapter/         # RecyclerView adapters
│   ├── chat/           # Chat activity
│   ├── contact/        # Contact management
│   ├── settings/       # Auto-response settings
│   └── viewmodel/      # ViewModels
└── MainActivity.kt
```

### Key Dependencies
- Room: Database ORM
- Kotlin Coroutines: Asynchronous programming
- Material Design: UI components
- Glide: Image loading
- RecyclerView: List displays

## 🎨 Customization

### Adding New Auto-Response Types
1. Extend the `AutoResponse` entity if needed
2. Update the repository logic in `processMessageAndGetAutoResponse`
3. Modify the UI in `AutoResponseSettingsActivity`

### Theming
- Colors defined in `colors.xml` (WhatsApp green theme)
- Styles in `themes.xml` with Material Design 3
- Custom drawables for message bubbles and buttons

## 🐛 Troubleshooting

### Common Issues
1. **Database errors**: Clear app data and restart
2. **Image loading issues**: Check storage permissions
3. **Build errors**: Clean and rebuild project

### Performance Tips
- Auto-responses process efficiently with Room queries
- RecyclerView uses DiffUtil for smooth scrolling
- Images are cached with Glide

## 📄 License

This project is created for educational purposes. Feel free to use and modify as needed.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

---

**Built with ❤️ using Kotlin and Modern Android Development practices**