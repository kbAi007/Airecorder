# Voice Recorder Android App

A production-ready Android application for voice recording with user management, built using modern Android development practices.

## Features

- **User Management**: Create and manage multiple users
- **Voice Recording**: Record high-quality audio (AAC, 44.1 kHz, 96 kbps)
- **Custom Naming**: Save recordings with user-defined names
- **File Management**: Automatic filename sanitization and conflict resolution
- **Playback**: Built-in audio player with play/pause controls
- **Storage**: Files saved in internal storage (`/data/data/<package>/files`)
- **Offline Support**: Works completely offline
- **Modern UI**: Jetpack Compose with Material 3 design

## Technical Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM with StateFlow
- **Database**: Room with SQLite
- **Dependency Injection**: Hilt
- **Audio**: MediaRecorder/MediaPlayer
- **Navigation**: Navigation Compose
- **Testing**: JUnit with MockK

## Architecture

### Data Layer
- **Entities**: `User`, `Recording` with Room annotations
- **DAOs**: Database access objects with Flow support
- **Repository**: Single source of truth for data operations
- **Database**: Room database with foreign key relationships

### Audio Layer
- **AudioFileManager**: Handles file operations and filename sanitization
- **AudioRecorder**: MediaRecorder wrapper with state management
- **AudioPlayer**: MediaPlayer wrapper with playback controls

### UI Layer
- **Screens**: UserListScreen, UserDetailScreen
- **ViewModels**: StateFlow-based with coroutines
- **Navigation**: Type-safe navigation between screens

## File Storage

Recordings are stored in the app's internal storage with the following structure:

```
/data/data/com.example.myapplication/files/
├── recording_name.m4a
├── recording_name-1.m4a
└── recording_name-2.m4a
```

### Filename Sanitization

User input is sanitized according to these rules:
- Convert to lowercase
- Replace spaces with underscores
- Remove invalid characters (keep only alphanumeric, underscore, hyphen)
- Truncate to 60 characters maximum
- Handle duplicates by appending `-1`, `-2`, etc.

## Permissions

- `RECORD_AUDIO`: Runtime permission for audio recording

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    createdAt INTEGER NOT NULL
);
```

### Recordings Table
```sql
CREATE TABLE recordings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    userId INTEGER NOT NULL,
    title TEXT NOT NULL,
    filePath TEXT NOT NULL,
    durationMs INTEGER NOT NULL,
    createdAt INTEGER NOT NULL,
    FOREIGN KEY(userId) REFERENCES users(id) ON DELETE CASCADE
);
```

## Testing

The app includes comprehensive unit tests:

- **AudioFileManagerTest**: Filename sanitization logic
- **UserDaoTest**: User database operations
- **RecordingDaoTest**: Recording database operations
- **VoiceRecorderRepositoryTest**: Repository integration tests

## Getting Started

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Run the app on a device or emulator

## Usage

1. **Add User**: Tap the + button to create a new user
2. **Select User**: Tap on a user to view their recordings
3. **Record Audio**: 
   - Enter a recording name
   - Tap "Start Recording"
   - Tap "Stop Recording" when done
4. **Playback**: Tap the play button to listen to recordings
5. **Delete**: Tap the delete button to remove recordings

## Audio Specifications

- **Format**: AAC in MPEG-4 container (.m4a)
- **Sample Rate**: 44.1 kHz
- **Bit Rate**: 96 kbps
- **Source**: Microphone

## Error Handling

- Graceful handling of recording failures
- File system error recovery
- Database constraint violations
- Permission denial scenarios

## Performance Considerations

- Efficient database queries with proper indexing
- Memory management for audio operations
- Proper cleanup of MediaRecorder/MediaPlayer resources
- StateFlow for reactive UI updates

## Future Enhancements

- Audio waveform visualization
- Recording quality settings
- Cloud backup integration
- Export/share functionality
- Audio effects and filters
