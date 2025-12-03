# Google Maps Integration Setup

## Quick Setup (2 steps)

### 1. Get API Key
1. Go to https://console.cloud.google.com/google/maps-apis
2. Create/select project
3. Enable **"Maps Embed API"**
4. Create API Key
5. Copy the key

### 2. Add Key to Config
Edit `src/main/resources/config.properties`:
```
google.maps.api.key=YOUR_ACTUAL_KEY_HERE
```

## What It Does
- Shows embedded Google Map on customer event details page
- Automatically displays event location
- Uses Google Maps Embed API (simplest, no JavaScript)
- Falls back gracefully if no API key

## Example
```
google.maps.api.key=AIzaSyABC123XYZ789_YourActualKeyHere
```

That's it! Run the app and view any event - map will load automatically.
