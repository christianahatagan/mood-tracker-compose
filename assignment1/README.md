# Project Title: Mood Tracker App

## I. Short Description (for a non-technical client)

The Mood Tracker App is a simple and friendly mobile application that helps users record their daily emotions and track how they feel over time.
Before using the app, each person can create a personal account by choosing a unique nickname and a password, or log in if they already have one.
Once logged in, users can select their daily mood (such as happy, sad, tired, or excited) and optionally write a short note about their day.
The app then displays all saved moods in a colorful list or calendar, helping users visualize their emotional patterns and overall well-being.
Its clean design and easy-to-use interface make it enjoyable for anyone, without requiring technical knowledge.

## II. Domain Details:

Entity: UserAccount
This entity represents a registered user in the system.
| Field Name | Type | Description |
| ------------- | ------- | ---------------------------------------------------------- |
| **userId** | Integer | A unique identifier automatically assigned to each user. |
| **nickname** | String | The user’s unique display name chosen during registration. |
| **password** | String | The password used to log in securely. |
| **email** | String | (Optional) The email address associated with the account. |
| **createdAt** | Date | The date when the account was created. |

Entity: MoodEntry
This entity represents one mood record that the user saves for a specific day.
| Field Name | Type | Description |
| ------------ | ------- | ------------------------------------------------------------------------------- |
| **id** | Integer | A unique identifier automatically generated for each mood entry. |
| **userId** | Integer | A reference to the user who created this mood entry. |
| **date** | Date | The day the mood was recorded. Each entry corresponds to one date. |
| **moodType** | String | The type of mood chosen by the user (e.g., “Happy”, “Sad”, “Tired”, “Excited”). |
| **note** | String | An optional short description written by the user about their day. |
| **colorTag** | String | A color (e.g., yellow for happy, blue for sad) used to visualize the mood. |

## III. CRUD Operations:

1. Create:

Purpose: To allow the user to create a new account or add a new mood entry.  
Actions:

- Account creation: The user enters a unique nickname and password.
- Mood creation: The logged-in user selects a mood, optionally adds a note, and saves it.  
  Result: A new UserAccount or MoodEntry record is created and stored in the database.  
  Example:
- Account: Nickname: Lily, Password: \*\*\*\* → new account saved.
- Mood: Happy, Note: Had coffee with friends → saved under Lily’s profile.

2. Read

Purpose: To display existing data for each user.  
Actions:

- On login, the app verifies nickname and password.
- After login, it retrieves all mood entries for that user.  
  Result: The user sees their personal mood history and notes.  
  Example: Lily logs in and sees her week’s moods with emojis and colors.

3. Update

Purpose: To modify user or mood data.  
Actions:

- The user can update their password or nickname.
- The user can edit a saved mood or note.  
  Result: The database updates the existing record.  
  Example: Lily changes her password or edits Tired to Happy.

4. Delete

Purpose: To remove data from the system.  
Actions:

- The user can delete their account.
- The user can delete specific mood entries.  
  Result: The corresponding record is permanently deleted from both local and remote databases.  
  Example: Lily deletes a duplicate mood entry.

## IV. Persistence Details — Local and Server Synchronization

The app uses both a local database (SQLite) and a remote server (REST API).  
Each CRUD operation synchronizes between them to ensure data safety and offline support.

| Operation | Local Action                                    | Server Action                                           |
| --------- | ----------------------------------------------- | ------------------------------------------------------- |
| Create    | New records (User or Mood) are saved locally.   | When online, data is also sent to the server.           |
| Read      | Data is read from the local database for speed. | The app checks for updates from the server when online. |
| Update    | Changes are applied locally first.              | Updates are synced to the server when connected.        |
| Delete    | Records are marked as deleted locally.          | They are also deleted on the server when back online.   |

This dual model ensures that data remains consistent and accessible on any device.

## V. Offline Scenarios (Device Offline Behavior)

The app works fully offline thanks to local storage.  
Each CRUD operation behaves predictably without internet access:

- Create (Offline): New accounts or moods are stored locally and tagged as pending sync. Uploaded when reconnected.
- Read (Offline): Users can log in (if cached) and view previous moods.
- Update (Offline): Edits are stored locally and synced later.
- Delete (Offline): Deleted records are flagged locally and removed from the server when online again.

This ensures the user experience is smooth and uninterrupted, allowing users to track emotions even without internet.
