<div align="center">

# 🔊 VolumePanel
**A modern, highly customizable Material 3 Volume Overlay & Hardware Key Replacement for Android.**

[![Package](https://img.shields.io/badge/Package-com.fauyds.volumepanel-blue?style=for-the-badge&logo=android)](#)
[![Execution](https://img.shields.io/badge/Engine-Accessibility%20Overlay-orange?style=for-the-badge)](#)
[![Telegram](https://img.shields.io/badge/Telegram-@allphonecustomization-2CA5E0?style=for-the-badge&logo=telegram)](https://t.me/allphonecustomization)

*Switch between classic Android volume panel styles, fine-tune slider geometry and track fills, customize per-element Monet and custom colors, and expand the panel with multi-stream controls, an equalizer, and media playback cards.*

</div>

## 📷 Screenshots
<p align="center">
<img src="screenshots/1.png" width="22%" />
<img src="screenshots/2.png" width="22%" />
<img src="screenshots/3.png" width="22%" />
<img src="screenshots/4.png" width="22%" />
<img src="screenshots/5.png" width="22%" />
<img src="screenshots/6.png" width="22%" />
<img src="screenshots/7.png" width="22%" />
<img src="screenshots/8.png" width="22%" />
<img src="screenshots/9.png" width="22%" />
<img src="screenshots/10.png" width="22%" />
<img src="screenshots/11.png" width="22%" />
<img src="screenshots/12.png" width="22%" />
</p>

---

## ✨ Key Highlights

* 🎨 **Classic & Legacy Android Panel Styles**: Choose from iconic volume UI layouts — including **Android 9 (PIE)** vertical panel with stacked ringer toggle and bottom tune strip, **Android 8 (OREO)** horizontal top sheet, **Android 6 (Marshmallow)** top bar with side gaps and chevron, and **Android 4.4.4 (KitKat)** Holo bar with expandable rows.
* 🎚️ **Slider Styles & Full Card Fill**: Switch sliders between **Default**, **M3**, **Straight**, **Wavy**, **Android 12**, and **Full Card** fill mode with adjustable inner edge padding, fill edge corner radius, and unfilled contrast tint.
* 📐 **Live Fine-Tune Preview & Geometry**: Real-time preview card with placement controls for screen edge (*Left / Right*), orientation (*Vertical / Horizontal*), vertical position, corner radius, panel thickness, and panel length.
* 🎛️ **Expandable Multi-Stream, Equalizer & Media Cards**: Expand the volume overlay on the fly to access separate volume sliders (*Alarm*, *Ring/Notification*, *Media*, etc.), a 5-band **Equalizer** (*60Hz*, *230H*, *910H*, *3.6k*, *14k* with *Normal* preset), and a **Media Player** card with playback controls and audio output indicator.
* 🎨 **Per-Element Accent Colors & Custom Color Picker**: Customize **Slider Color** and **Card Background Color** independently across *Light* and *Dark* modes using Monet accents (*Hue Shift*, *Saturation*, *Brightness*) or a dedicated **Custom** tab with *Hue*, *Chroma*, *Tone*, and HEX (`#8EC5FF`) controls.
* ⚡ **Global Volume Key Interception & Live Testing**: Replace the stock volume overlay across apps with quick access to **Accessibility** settings and a **Test Overlay** trigger right from the main screen.

---

## 🛠️ Feature Breakdown

### 1. 🎨 Styles & Overlay Activation
Manage system replacement and pick your preferred volume panel layout from the **Styles** tab:
* **System Overlay Controls**:
  * **Replace Volume Panel**: Toggle global interception of hardware volume keys across applications.
  * **Accessibility Shortcut & Test Overlay**: Quick button to open Accessibility settings and a **Test Overlay** button to preview the live volume panel immediately.
  * **Collapsible Active Preview Card**: Live interactive preview of the selected style with a **Collapse / Expand** toggle.
* **Available Styles**:
  * **Android 9 (`PIE`)**: Vertical volume panel with stacked ringer controls, slim dot slider, and action/tune buttons.
  * **Android 8 (`OREO`)**: Horizontal top sheet layout spanning edge-to-edge at the top of the screen.
  * **Android 6 (`Marshmallow`)**: Top volume bar with `8dp` side gaps and expandable chevron.
  * **Android 4.4.4 (`KitKat`)**: Holo-styled bar with `16dp` side gaps and expandable stream rows.

---

### 2. 🎚️ Slider Styles, Geometry & Placement
Fine-tune how sliders and panel containers look and behave inside the **Fine-Tune** tab:
* **Live Fine-Tune Preview**: Real-time preview card showing the active style, orientation, and corner radius badge (e.g., `8dp`) as you adjust controls.
* **Slider Style & Track**:
  * **Slider Style Modes**: Choose between **Default**, **M3**, **Straight**, **Wavy**, **Android 12**, and **Full Card**, complete with an **Interactive Preview** slider (including percentage readout in *Full Card* mode).
  * **Full Card & Track Tuning**: Adjust **Inner Edge Padding** (`0.0 dp` for edge-to-edge card fill), **Fill Edge Corner Radius**, **Unfilled Contrast Tint** percentage, and a one-tap **Reset to Defaults** button.
* **Geometry & Placement**:
  * **Screen Edge**: Position the overlay along the **Left Edge** or **Right Edge**.
  * **Panel Orientation**: Switch between **Vertical** and **Horizontal** layouts.
  * **Position & Dimensions**: Fine-tune **Vertical Position** (distance from top edge), **Corner Radius**, **Panel Thickness** (slider card width/height), and **Panel Length** (primary slider span).

---

### 3. 🎨 Colors, Behavior, Streams & Expanded Cards
Customize surface tones, key response, and extra expandable cards:
* **Color & Surface**:
  * **Per-Element Accent Colors**: Dedicated color editor supporting **Light** and **Dark** modes, allowing separate customization for **1. Slider Color** and **2. Card Background Color**.
  * **Monet & Custom Color Modes**: Pick *Default*, *Primary*, *Secondary*, *Tertiary*, or *Custom* color modes. Adjust **Hue Shift**, **Saturation**, and **Brightness** sliders, or switch to the **Custom** tab to fine-tune **Hue**, **Chroma**, **Tone**, and exact HEX color codes.
  * **Opacity & Readouts**: Adjust **Panel Opacity** and **Backdrop Dimming** (screen scrim), and toggle **Show Percentage Readout** and **Show Stream Badge** (*Media*, *Ring*, *Alarm*).
* **Behavior & Action Buttons**:
  * **Auto-Dismiss Timeout**: Choose how long the overlay stays visible (`1.5s`, `3.0s`, `5.0s`).
  * **Volume Key Target**: Select target stream behavior (*Smart*, *Media*, *Ring*, etc.).
  * **Haptic & Button Tweaks**: Toggle **Haptic Tick Feedback**, **Hold Button to Change Volume** (continuous adjustment while holding volume keys), **1:1 Square Buttons** for action controls, and **Bottom Action Buttons** (placing buttons below the *Full Card* slider in horizontal *Android 9* mode).
* **Expandable Cards (Multi-Stream, Equalizer & Media)**:
  * **Expandable Stream Drawer**: Expand a multi-slider drawer showing individual volume controls (such as *Alarm*, *Ring/Silent*, and *Media*).
  * **Equalizer Card**: Toggle and expand an on-overlay **Equalizer** card with preset selector (*Normal*) and frequency bands (*60Hz*, *230H*, *910H*, *3.6k*, *14k*).
  * **Media Playback Card**: Toggle and expand a **Media Player** card featuring track/output info (*Speaker*), playback buttons (previous, play/pause, next), timeline scrub bar, and sync badge.

*✨ ...and plenty of additional refinements, polish, and layout improvements under the hood.*

---

## 🔒 Required Permissions Checklist

To intercept hardware volume keys and display the custom volume overlay across apps, VolumePanel uses the following permissions and services:

| Permission / Service | Purpose |
| :--- | :--- |
| **Draw Over Other Apps** (`SYSTEM_ALERT_WINDOW`) | Renders the floating volume panel, multi-stream sliders, equalizer card, and media controls over active apps. |
| **Accessibility Service** | Intercepts hardware volume key presses globally to launch and control the custom volume overlay. |
| **Audio & Do Not Disturb / Notification Policy Access** *(where applicable)* | Adjusts media, ring, alarm, and notification volume streams and ringer modes. |

---

## 👨‍💻 Developer & Community

* **Creator & Lead Developer**: Maxim Tarna
* **Package Name**: `com.fauyds.volumepanel`
* **Telegram Channel**: [t.me/allphonecustomization](https://t.me/allphonecustomization) — *Join our community for custom themes, presets, setup guides, exclusive updates, and feedback!*
