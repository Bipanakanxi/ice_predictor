# Ice Predictor UI — VS Code Android Project (100% Free & Offline)

यो पूर्ण Android प्रोजेक्ट VS Code बाट सिधै खोलेर एडिट गर्न र APK बनाउन तयार पारिएको छ। यसमा कुनै लाइसेन्स की, VPS लगइन वा इन्टरनेट अनुमति छैन।

## मुख्य फाइलहरू
- `app/src/main/assets/index.html` — मुख्य UI, Floating Window, Bubble, Laser Scanner र Weighted Random Simulator।
- `app/src/main/java/com/myice/simulator/MainActivity.java` — Android Floating Overlay (`WindowManager`), Dragging, Bubble Resize, र Laser Overlay ब्रिज।
- `app/src/main/AndroidManifest.xml` — केवल `SYSTEM_ALERT_WINDOW` अनुमति।
- `.github/workflows/build-apk.yml` — Android Studio बिना नै नि:शुल्क APK बनाउने GitHub Actions फाइल।

## VS Code बाट APK बनाउने २ सजिला तरिका

### तरिका १: GitHub Actions बाट (सबैभन्दा सजिलो — Android Studio चाहिँदैन)
1. यो फोल्डरलाई VS Code मा खोल्नुहोस्।
2. GitHub मा नयाँ Repository बनाउनुहोस् र VS Code बाट यो प्रोजेक्ट Push गर्नुहोस्।
3. GitHub को **Actions** ट्याबमा जानुहोस् — करिब २ मिनेटमा `IcePredictorUI-APK` तयार हुन्छ।
4. त्यहाँबाट `app-debug.apk` डाउनलोड गरेर फोनमा इन्स्टल गर्नुहोस्।

### तरिका २: आफ्नै Windows कम्प्युटरमा (यदि JDK 17 + Android SDK + Gradle छ भने)
VS Code को Terminal मा यो कमाण्ड चलाउनुहोस्:
```bash
gradle assembleDebug
```
तयार भएको APK यहाँ बन्छ:
`app/build/outputs/apk/debug/app-debug.apk`
