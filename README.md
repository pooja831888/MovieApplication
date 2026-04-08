# 🎬 Movie Watchlist Android App

A modern Android application for browsing movies, managing a personal watchlist, tracking watched parts, and marking movies as completed. Built with Jetpack Compose, MVVM architecture, and Room persistence.

## 📱 Features

### Core Features
- **Browse Movies**: Scrollable list of movies with posters, titles, years, genres, ratings, and directors
- **Search & Filter**: Search by title and filter by genre (All, Sci-Fi, Thriller, Drama, Comedy)
- **Sort Options**: Sort movies by title, year, or rating
- **Movie Details**: View complete movie information including description and parts/episodes
- **Watchlist Management**: Add/remove movies to personal watchlist
- **Track Progress**: Mark individual parts as watched (for multipart movies like trilogies)
- **Completion Status**: Mark movies as completed when all parts are watched
- **Persistent Storage**: All data survives app restarts using Room database


### Edge Cases Handled
- Null values handled gracefully (rating → "Not rated", duration → "Duration unknown")
- Empty parts array → "No parts listed" with disabled checklist
- Empty search results → "No movies found"
- Empty watchlist → Friendly empty state message
- Null poster → Placeholder image

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material3
- **Architecture**: MVVM with StateFlow
- **Dependency Injection**: Hilt
- **Database**: Room
- **JSON Parsing**: Gson
- **Image Loading**: Coil
- **Navigation**: Compose Navigation
- **Async Programming**: Coroutines + Flow

## 🏗️ Architecture Overview

The app follows **MVVM (Model-View-ViewModel)** architecture with Clean Architecture principles:
