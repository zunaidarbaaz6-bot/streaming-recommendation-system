#!/bin/bash
echo "=========================================="
echo "STREAMING RECOMMENDATION SYSTEM"
echo "Compiling and Running..."
echo "=========================================="

mkdir -p out

echo "Compiling Java files..."
javac -d out -sourcepath src/main/java \
  src/main/java/com/streaming/model/SubscriptionPlan.java \
  src/main/java/com/streaming/model/UserPreferences.java \
  src/main/java/com/streaming/datastructures/TrieNode.java \
  src/main/java/com/streaming/datastructures/Trie.java \
  src/main/java/com/streaming/datastructures/InvertedIndex.java \
  src/main/java/com/streaming/algorithms/SpellChecker.java \
  src/main/java/com/streaming/algorithms/SearchHistory.java \
  src/main/java/com/streaming/algorithms/WordCompletion.java \
  src/main/java/com/streaming/engine/PageRanker.java \
  src/main/java/com/streaming/engine/RecommendationEngine.java \
  src/main/java/com/streaming/engine/SearchEngine.java \
  src/main/java/com/streaming/validator/RegexValidator.java \
  src/main/java/com/streaming/crawler/CSVDataLoader.java \
  src/main/java/com/streaming/gui/MainGUI.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation SUCCESS!"
    echo "Launching application..."
    java -cp out com.streaming.gui.MainGUI
else
    echo "✗ Compilation FAILED!"
    exit 1
fi
