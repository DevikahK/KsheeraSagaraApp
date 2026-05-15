# 🐄 KsheeraSagara — Dairy Farm Profit & Loss Tracker

> *"Ksheer Sagara"*   
> A smart companion for rural dairy farmers to track income, expenses, and real profitability — powered by AI.

---

## 📖 About the App

**KsheeraSagara** is an Android app built for dairy farmers who want to move beyond guesswork and understand their actual farm profitability. Whether you manage a single cow or a full herd, this app helps you log daily milk sales, track every rupee spent on fodder, medicine, and labour, and instantly see your **real profit per litre**.

No internet required for core features. Simple UI. Designed for rural farmers.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🥛 **Daily Milk Income Logging** | Record litres sold and price per litre each day |
| 💸 **Expense Tracking** | Log expenses by category — fodder, medical, labour, and more |
| 📊 **Profit Per Litre Analysis** | See your actual net profit after all costs, per litre |
| 🐄 **Cow-wise Analysis** | Break down income and expenses per individual cow |
| 🤖 **AI Cost-Cutting Tips** | Get personalised suggestions powered by Google Gemini API |
| 📅 **Monthly Report Export** | Generate and share monthly profit/loss summaries |
| 🗄️ **Offline-First with Room DB** | All data stored locally — no internet needed for daily use |

---

## 🛠️ Tech Stack

- **Language:** Kotlin
- **Database:** Room DB (SQLite abstraction, offline-first)
- **AI Integration:** Google Gemini API (cost-cutting recommendations)
- **Architecture:** MVVM
- **Platform:** Android

---


## 🚀 Getting Started

### Prerequisites

- Android Studio (latest stable)
- Android SDK (API 24+)
- A valid **Google Gemini API key**

### Setup

1. **Clone the repository**
```bash
   git clone https://github.com/DevikahK/KsheeraSagaraApp.git
   cd KsheeraSagaraApp
```

2. **Add your Gemini API key**

   Open or create `local.properties` in the project root and add:
```properties
   GEMINI_API_KEY=your_api_key_here
```

3. **Open in Android Studio**
   - File → Open → select the cloned folder
   - Let Gradle sync complete

4. **Run the app**
   - Connect a device or start an emulator
   - Click ▶️ **Run**

---

## 📂 Project Structure

```
KsheeraSagaraApp/
├── app/
│   └── src/
│       └── main/
│           ├── java/             # Kotlin source files
│           ├── res/              # Layouts, drawables, strings
│           └── AndroidManifest.xml
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 🤖 AI-Powered Tips (Gemini API)

KsheeraSagara uses the **Google Gemini API** to analyse your farm's expense pattern and suggest practical, localised cost-cutting advice — such as optimising fodder costs, scheduling veterinary care, or identifying high-expense periods.

> Gemini tips require an active internet connection.

---

## 📤 Monthly Report Export

At the end of each month, export a full profit & loss summary that includes:
- Total milk income
- Total expenses (category-wise)
- Net profit / loss
- Profit per litre
- Cow-wise breakdown

Reports can be shared via WhatsApp, email, or saved locally.

---

## 🌱 Why KsheeraSagara?

Most dairy farmers in India track finances in notebooks or not at all. This leads to hidden losses — money spent on fodder or medicine that quietly eats into profits. KsheeraSagara brings simple digital bookkeeping designed specifically for dairy farms, with an AI layer that makes sense of the numbers and gives actionable advice in plain language.

---

## 🤝 Contributing

Contributions are welcome! Here's how:

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "Add your feature"`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

Please make sure your code follows the existing Kotlin style and includes comments where needed.

---

## 👩‍💻 Author

**Devikah K**  
[GitHub @DevikahK](https://github.com/DevikahK)

---

> *Built with ❤️ for the dairy farming community of India.*
