@echo off
echo ==========================================
echo STREAMING RECOMMENDATION SYSTEM
echo Compiling and Running...
echo ==========================================

mkdir out 2>nul

echo Compiling Java files...
javac -d out -sourcepath src/main/java ^
  src/main/java/com/streaming/model/SubscriptionPlan.java ^
  src/main/java/com/streaming/model/UserPreferences.java ^
  src/main/java/com/streaming/datastructures/TrieNode.java ^
  src/main/java/com/streaming/datastructures/Trie.java ^
  src/main/java/com/streaming/datastructures/InvertedIndex.java ^
  src/main/java/com/streaming/algorithms/SpellChecker.java ^
  src/main/java/com/streaming/algorithms/SearchHistory.java ^
  src/main/java/com/streaming/algorithms/WordCompletion.java ^
  src/main/java/com/streaming/engine/PageRanker.java ^
  src/main/java/com/streaming/engine/RecommendationEngine.java ^
  src/main/java/com/streaming/engine/SearchEngine.java ^
  src/main/java/com/streaming/validator/RegexValidator.java ^
  src/main/java/com/streaming/crawler/CSVDataLoader.java ^
  src/main/java/com/streaming/gui/MainGUI.java

if %errorlevel% neq 0 (
    echo Compilation FAILED!
    pause
    exit /b 1
)

echo Compilation SUCCESS!
echo Launching application...
java -cp out com.streaming.gui.MainGUI
pause
