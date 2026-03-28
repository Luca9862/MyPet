# MyPet

A Flutter app to manage your pet's life — track health, vaccines, vet visits, notes, and daily activity.

## Features

- **Pet Profile**: Register your pet with photo, breed, weight, chip number, and more
- **Vaccinations**: Track vaccines with recall dates
- **Vet Visits**: Record veterinary appointments
- **Notes & Medicines**: Keep notes about your pet's health
- **Activity Tracker**: Built-in step counter with calorie calculation
- **Emergency Contacts**: Quick access to emergency numbers

## Tech Stack

- **Flutter** with Material 3
- **Hive** for local storage
- **Provider** for state management

## Getting Started

```bash
flutter pub get
flutter run
```

## Project Structure

```
lib/
├── main.dart
├── models/          # Hive data models (Pet, Vaccine, Visit, Note)
├── providers/       # ChangeNotifier providers
└── screens/         # UI screens organized by feature
    ├── home/
    ├── pet/
    ├── medical/
    ├── notes/
    ├── steps/
    ├── emergency/
    └── settings/
```
