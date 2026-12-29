# Dardasha

A one-to-one Android chat app in Java, using Firebase Authentication and Realtime Database.

## Screenshots

| Chats | Conversation |
| --- | --- |
| <img src="docs/chats.png" width="240" alt="Chat list with the latest message and unread count"> | <img src="docs/chat.png" width="240" alt="Conversation between two people"> |

## Features

- Sign up, log in and password reset by email
- Real-time messages with server timestamps
- Chat list with the latest message, time and unread count
- People list to start a new chat
- Editable name and status
- Light and dark theme

## Built with

Java 11, Material Components, RecyclerView, ViewPager2, Firebase Authentication, Firebase Realtime Database, JUnit

## Data and privacy

```
users/{uid}                 name and status, visible to signed-in users
messages/{chatId}/{id}      readable only by the two people in the chat
userChats/{uid}/{otherUid}  chat list summary, readable only by its owner
```

- Firebase Authentication handles passwords. The app never saves them.
- `chatId` is the two user IDs in alphabetical order, so both people reach the same chat.
- `firebase/database.rules.json` enforces access on the server. Users can't read other people's chats, send as someone else, or edit sent messages.
- Messages are not end-to-end encrypted.

## Run it

1. Create a Firebase project. Turn on Email/Password sign-in and Realtime Database.
2. Add an Android app with the package name `com.example.whatsapp`, then put its `google-services.json` in `app/`.
3. Paste `firebase/database.rules.json` into Realtime Database > Rules and publish.
4. Open the folder in Android Studio and run the app. Use two accounts to test a chat.

The package name comes from the first version of this project. To change it, edit `applicationId` and register the new name in Firebase.

## Limits

There are no push notifications, photos, group chats or calls yet. The app loads the latest 100 messages of a chat and up to 200 people.
