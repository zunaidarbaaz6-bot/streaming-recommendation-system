# 🎬 Streaming Subscription Recommendation System

> University of Windsor | COMP 2540 Advanced Computing Concepts | Group 14 | 2025

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.java.com)
[![Status](https://img.shields.io/badge/status-complete-brightgreen.svg)]()
[![University](https://img.shields.io/badge/university-Windsor-blue.svg)]()

A comprehensive Java-based system that analyzes **19 subscription plans** across **4 streaming services** using advanced data structures and algorithms to provide personalized recommendations.

---

## 👥 Group 14 - Team Members & Contributions

| Member | Contribution | Algorithm/Data Structure | Java Files |
|---|---|---|---|
| Ajay Kasturi | Web Crawler & HTML Parser | CSV Parser O(n) | CSVDataLoader.java, HTMLParser.java |
| Mohammed Farhan Anwar | Page Ranking & Recommendation | TF-IDF, Weighted Scoring | PageRanker.java, RecommendationEngine.java |
| John Rahul Vijay Raj | Word Completion & Frequency | Trie Data Structure | WordCompletion.java, Trie.java, TrieNode.java |
| Naga Sai Bharath Potla | Inverted Indexing & Regex | HashMap Inverted Index | InvertedIndex.java, RegexValidator.java |
| **M A Zunaid Arbaaz** | **Spell Checking & Search Frequency** | **Levenshtein Edit Distance (DP), HashMap** | **SpellChecker.java, SearchHistory.java** |

---

## 🏗️ System Architecture

```
Multi-Layer Architecture (Facade Design Pattern)
├── Presentation Layer     → MainGUI.java (Java Swing, dark theme)
├── Business Logic Layer   → SearchEngine.java (Facade)
│   ├── PageRanker.java    → TF-IDF ranking
│   └── RecommendationEngine.java → Weighted scoring
├── Data Access Layer      → InvertedIndex.java, CSVDataLoader.java, Trie.java
└── Validation Layer       → RegexValidator.java
```

---

## 🚀 Features

| Feature | Algorithm | Complexity |
|---|---|---|
| Word Completion | Trie | O(k) prefix lookup |
| Spell Checking | Levenshtein Edit Distance (DP) | O(m×n) |
| Search Frequency | HashMap | O(1) average |
| Page Ranking | TF-IDF | O(n×k) |
| Inverted Indexing | HashMap<String, Set<Integer>> | O(1) lookup |
| Frequency Count | HashMap | O(1) average |
| Data Validation | Regular Expressions | O(n) |

---

## 📊 System Statistics

- ✅ **19** subscription plans indexed
- ✅ **4** streaming services (Prime Video, Disney+, Crave, Apple TV+)
- ✅ **83** unique words in inverted index
- ✅ **O(1)** average search performance
- ✅ **O(k)** autocomplete lookup time
- ✅ Edit distance ≤ 2 for spell suggestions
- ✅ **0-100** weighted recommendation scoring

---

## 🛠️ Tech Stack

- **Language**: Java 17+
- **GUI**: Java Swing (custom dark theme)
- **Build**: No external dependencies (pure Java)
- **IDE**: IntelliJ IDEA 2024

---

## ▶️ How to Run

### Option 1: Using IntelliJ IDEA
1. Open IntelliJ IDEA
2. File → Open → select `streaming-recommendation-system` folder
3. Right-click `MainGUI.java` → Run

### Option 2: Command Line

```bash
# Navigate to project root
cd streaming-recommendation-system

# Compile all Java files
javac -d out -sourcepath src/main/java src/main/java/com/streaming/gui/MainGUI.java

# Run the application
java -cp out com.streaming.gui.MainGUI
```

### Option 3: Using the batch script (Windows)
```bash
compile_and_run.bat
```

### Option 4: Using shell script (Mac/Linux)
```bash
chmod +x compile_and_run.sh
./compile_and_run.sh
```

---

## 📁 Project Structure

```
streaming-recommendation-system/
│
├── src/main/java/com/streaming/
│   ├── model/
│   │   ├── SubscriptionPlan.java      # Data model
│   │   └── UserPreferences.java       # User preferences model
│   │
│   ├── datastructures/
│   │   ├── Trie.java                  # Trie for word completion
│   │   ├── TrieNode.java              # Trie node
│   │   └── InvertedIndex.java         # HashMap-based inverted index
│   │
│   ├── algorithms/
│   │   ├── SpellChecker.java          # ★ Levenshtein Edit Distance (Zunaid)
│   │   ├── SearchHistory.java         # ★ HashMap frequency tracking (Zunaid)
│   │   └── WordCompletion.java        # Trie-based autocomplete (John)
│   │
│   ├── engine/
│   │   ├── SearchEngine.java          # Facade - main entry point
│   │   ├── PageRanker.java            # TF-IDF ranking (Farhan)
│   │   └── RecommendationEngine.java  # Weighted scoring (Farhan)
│   │
│   ├── validator/
│   │   └── RegexValidator.java        # Regex validation (Naga)
│   │
│   ├── crawler/
│   │   └── CSVDataLoader.java         # CSV parser O(n) (Ajay)
│   │
│   └── gui/
│       └── MainGUI.java               # Java Swing GUI (All members)
│
├── data/
│   └── subscription_plans.csv         # Sample data
│
├── compile_and_run.sh                 # Unix run script
├── compile_and_run.bat                # Windows run script
└── README.md
```

---

## 🔬 Algorithm Details

### Spell Checking (M A Zunaid Arbaaz)
```java
// Levenshtein Edit Distance - Dynamic Programming
// Time: O(m×n) | Space: O(m×n)
int[][] dp = new int[m + 1][n + 1];
for (int i = 1; i <= m; i++) {
    for (int j = 1; j <= n; j++) {
        if (word1.charAt(i-1) == word2.charAt(j-1))
            dp[i][j] = dp[i-1][j-1];
        else
            dp[i][j] = 1 + Math.min(dp[i-1][j],
                           Math.min(dp[i][j-1], dp[i-1][j-1]));
    }
}
```

### Search Frequency (M A Zunaid Arbaaz)
```java
// HashMap-based frequency tracking
// Time: O(1) average
frequencyMap.put(query, frequencyMap.getOrDefault(query, 0) + 1);
```

### TF-IDF Page Ranking (Mohammed Farhan Anwar)
```java
double tf  = (double) termCount / totalTerms;
double idf = Math.log((double) totalDocs / (docsWithTerm + 1)) + 1;
double score = tf * idf;
```

---

## 📸 Screenshots

See `docs/screenshots/` folder for full application screenshots.

---

## 📚 References

- Cormen et al. *Introduction to Algorithms* (CLRS) - Dynamic Programming, Hash Tables
- Levenshtein, V.I. (1966) - Edit Distance Algorithm
- Salton & Buckley (1988) - TF-IDF Implementation

---

## 📄 License

Academic project - University of Windsor, 2025. Group 14.
