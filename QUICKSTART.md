# Doodle Jump - Quick Start (5 minutes)

## 🚀 Get Running in 5 Steps

### Step 1: Open in Android Studio
```
File → Open
Select: /Users/alex/LocalDoc/alexey/mini-games/doodle-j
```

### Step 2: Sync Gradle
- Android Studio will prompt to sync
- Click "Sync Now" button
- Wait for completion (~1-2 minutes)

### Step 3: Run the App
- Click **Run** button (▶) or press **Shift + F10**
- Select target:
  - **Emulator** (recommended for first time)
  - **Physical device** (if connected via USB)

### Step 4: Play!
```
Main Menu:
  - PLAY button     → Start game
  - SETTINGS button → Toggle music/sound
  - ACHIEVEMENTS    → View unlocked achievements

During Game:
  - Tap LEFT side   → Move character left
  - Tap RIGHT side  → Move character right
  - Auto-jump       → Happens on platform contact
  - Bonuses         → Collect for special abilities

Game Over:
  - PLAY AGAIN      → Restart game
  - MENU            → Back to main menu
```

### Step 5: Customize (Optional)
```bash
# Change graphics
python3 generate_graphics.py

# Modify gameplay
Edit: app/src/main/java/com/example/doodlejump/viewmodel/GameViewModel.kt
```

---

## 📱 What You'll See

### Main Menu
- Title icon (✨)
- Three colorful buttons
- Gradient blue background

### Game Screen
- Platforms scrolling up
- Character jumping
- Bonuses to collect
- Monsters to avoid
- Menu button (top left)

### Settings
- Music on/off button
- Sound effects on/off button
- Back button

### Achievements
- 3 achievement tiers
- Locked/unlocked states
- Unlocked at heights: 100, 500, 1000

---

## 🎮 Game Rules

**Goal**: Reach the highest height possible

**Controls**:
- Left tap → Move character left
- Right tap → Move character right
- Jumping is automatic

**Platforms**:
- 🟩 Green = Normal (safe)
- 🟧 Orange = Moving (side to side)
- 🟪 Purple = Breakable (disappears after use)
- 🟨 Yellow = Spring (high jump!)

**Bonuses**:
- 🌟 Spring → Jump much higher
- 🚀 Rocket → Fast ascent for 3 seconds
- 🛡️ Shield → Survive one monster hit

**Dangers**:
- 👹 Red Monsters → Game over if touched (unless shielded)
- Falling → Game over if too far down

---

## ⚙️ System Requirements

- **Android Studio**: Hedgehog or later
- **Android SDK**: API 34 (will download if needed)
- **Gradle**: 8.4+ (auto-managed)
- **Device**: Android 7.0+ (API 24+)

---

## 🔧 Troubleshooting (Quick Fixes)

### App won't build
```bash
./gradlew clean
./gradlew build
```

### Still not working
```bash
# Rebuild resources
rm -rf app/build
./gradlew build
```

### Missing graphics
```bash
python3 generate_graphics.py
# Then rebuild in Android Studio
```

---

## 📚 File Locations

Key files you might want to edit:

| What | Where |
|------|-------|
| Game Physics | `app/src/main/java/.../viewmodel/GameViewModel.kt` |
| UI Layout | `app/src/main/java/.../ui/screen/*.kt` |
| Graphics | `app/src/main/res/drawable/*.png` |
| Generate Images | `generate_graphics.py` |
| Settings | `app/src/main/java/.../viewmodel/SettingsViewModel.kt` |

---

## 💡 Tips

✅ **First Time**: Use Android Emulator
```
Android Studio > Device Manager > Create new device > Pixel 6 > API 34
```

✅ **Fastest Build**: Skip ProGuard
- Build > Clean Project
- Run (will use debug build)

✅ **Debug Gameplay**: Use Android Logcat
- View → Tool Windows → Logcat
- Watch console output while playing

✅ **Customize Colors**: Edit `generate_graphics.py`
```python
create_button("btn_play", 280, 100, (76, 175, 80))  # Change RGB values
```

✅ **Modify Difficulty**: Edit `GameViewModel.kt`
```kotlin
var newVelocityY = char.velocityY + 0.7f  // Increase = faster gravity
```

---

## 🎯 What's Working

✅ Main menu navigation
✅ Game physics & collision
✅ Platform generation
✅ Monster AI
✅ Bonus system
✅ Achievement tracking
✅ Settings (music/sfx toggle)
✅ Game over screen
✅ All image-based UI
✅ Responsive design

---

## 🚦 Next Actions

1. **Open Android Studio now**
2. **Click Run**
3. **Play the game**
4. **Come back to customize**

---

**That's it! You're ready to go.** 🎮✨

Questions? Check:
- `README.md` - Full feature list
- `SETUP.md` - Detailed setup instructions
- `PROJECT_SUMMARY.md` - Architecture overview
