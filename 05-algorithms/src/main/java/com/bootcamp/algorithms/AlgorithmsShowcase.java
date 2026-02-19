package com.bootcamp.algorithms;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ============================================================================
 * EN ÇOK KULLANILAN ALGORİTMALAR - Senior Developer Bootcamp
 * ============================================================================
 *
 * Mülakatlarda ve günlük işlerde en sık karşılaşılan algoritmalar:
 *
 * 1. SORTING          - Sıralama (MergeSort, QuickSort)
 * 2. SEARCHING        - Arama (Binary Search, Two Pointers)
 * 3. SLIDING WINDOW   - Kayan pencere
 * 4. HASH MAP tricks  - Frequency counting, Two Sum
 * 5. DYNAMIC PROG.    - Dinamik programlama
 * 6. RECURSION        - Özyineleme + Memoization
 * 7. GREEDY           - Açgözlü algoritmalar
 * 8. BFS / DFS        - Graf traversal
 * ============================================================================
 */
public class AlgorithmsShowcase {

    // ========================================================================
    // 1. SORTING ALGORITHMS
    // ========================================================================

    // Merge Sort - O(n log n) guaranteed, stable
    static void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    static void merge(int[] arr, int left, int mid, int right) {
        int[] temp = new int[right - left + 1];
        int i = left, j = mid + 1, k = 0;

        while (i <= mid && j <= right) {
            temp[k++] = arr[i] <= arr[j] ? arr[i++] : arr[j++];
        }
        while (i <= mid) temp[k++] = arr[i++];
        while (j <= right) temp[k++] = arr[j++];

        System.arraycopy(temp, 0, arr, left, temp.length);
    }

    // Quick Sort - O(n log n) average, in-place
    static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pivot = partition(arr, low, high);
            quickSort(arr, low, pivot - 1);
            quickSort(arr, pivot + 1, high);
        }
    }

    static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] < pivot) {
                i++;
                int temp = arr[i]; arr[i] = arr[j]; arr[j] = temp;
            }
        }
        int temp = arr[i + 1]; arr[i + 1] = arr[high]; arr[high] = temp;
        return i + 1;
    }

    // ========================================================================
    // 2. BINARY SEARCH - O(log n)
    // ========================================================================
    // Sıralı dizide arama. Her adımda arama alanını yarıya indirme.

    static int binarySearch(int[] arr, int target) {
        int left = 0, right = arr.length - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2; // Overflow önleme
            if (arr[mid] == target) return mid;
            if (arr[mid] < target) left = mid + 1;
            else right = mid - 1;
        }
        return -1; // Not found
    }

    // Binary Search variant: İlk oluşum pozisyonu
    static int firstOccurrence(int[] arr, int target) {
        int left = 0, right = arr.length - 1, result = -1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] == target) {
                result = mid;
                right = mid - 1; // Sola devam et
            } else if (arr[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return result;
    }

    // ========================================================================
    // 3. TWO POINTERS PATTERN
    // ========================================================================
    // Sorted array'de iki eleman toplamı, palindrom kontrolü vs.

    // İki sayının toplamı hedef değere eşit mi? (sorted array)
    static int[] twoSumSorted(int[] arr, int target) {
        int left = 0, right = arr.length - 1;
        while (left < right) {
            int sum = arr[left] + arr[right];
            if (sum == target) return new int[]{left, right};
            if (sum < target) left++;
            else right--;
        }
        return new int[]{-1, -1};
    }

    // String palindrom kontrolü
    static boolean isPalindrome(String s) {
        int left = 0, right = s.length() - 1;
        while (left < right) {
            if (s.charAt(left) != s.charAt(right)) return false;
            left++;
            right--;
        }
        return true;
    }

    // ========================================================================
    // 4. SLIDING WINDOW PATTERN
    // ========================================================================
    // Sabit veya değişken boyutlu pencere ile alt dizi problemleri.

    // Sabit boyutlu pencere: K boyutlu alt dizinin maximum toplamı
    static int maxSumSubarray(int[] arr, int k) {
        int windowSum = 0;
        for (int i = 0; i < k; i++) windowSum += arr[i];

        int maxSum = windowSum;
        for (int i = k; i < arr.length; i++) {
            windowSum += arr[i] - arr[i - k]; // Pencereyi kaydır
            maxSum = Math.max(maxSum, windowSum);
        }
        return maxSum;
    }

    // Değişken boyutlu pencere: Toplamı >= target olan en kısa alt dizi
    static int minLengthSubarraySum(int[] arr, int target) {
        int windowSum = 0, minLen = Integer.MAX_VALUE;
        int left = 0;
        for (int right = 0; right < arr.length; right++) {
            windowSum += arr[right];
            while (windowSum >= target) {
                minLen = Math.min(minLen, right - left + 1);
                windowSum -= arr[left++];
            }
        }
        return minLen == Integer.MAX_VALUE ? 0 : minLen;
    }

    // Tekrarsız en uzun alt string
    static int longestSubstringWithoutRepeating(String s) {
        Map<Character, Integer> lastSeen = new HashMap<>();
        int maxLen = 0, left = 0;
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            if (lastSeen.containsKey(c)) {
                left = Math.max(left, lastSeen.get(c) + 1);
            }
            lastSeen.put(c, right);
            maxLen = Math.max(maxLen, right - left + 1);
        }
        return maxLen;
    }

    // ========================================================================
    // 5. HASH MAP TRICKS
    // ========================================================================

    // Two Sum (unsorted) - O(n)
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            int complement = target - nums[i];
            if (seen.containsKey(complement)) {
                return new int[]{seen.get(complement), i};
            }
            seen.put(nums[i], i);
        }
        return new int[]{-1, -1};
    }

    // Anagram kontrolü
    static boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) return false;
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - 'a']++;
            count[t.charAt(i) - 'a']--;
        }
        for (int c : count) if (c != 0) return false;
        return true;
    }

    // En sık tekrar eden K eleman
    static List<Integer> topKFrequent(int[] nums, int k) {
        Map<Integer, Long> frequency = Arrays.stream(nums)
                .boxed()
                .collect(Collectors.groupingBy(n -> n, Collectors.counting()));

        return frequency.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .limit(k)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // ========================================================================
    // 6. DYNAMIC PROGRAMMING
    // ========================================================================

    // Fibonacci - Memoization (Top-Down)
    static long fibMemo(int n, Map<Integer, Long> memo) {
        if (n <= 1) return n;
        if (memo.containsKey(n)) return memo.get(n);
        long result = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
        memo.put(n, result);
        return result;
    }

    // Fibonacci - Tabulation (Bottom-Up)
    static long fibTab(int n) {
        if (n <= 1) return n;
        long prev2 = 0, prev1 = 1;
        for (int i = 2; i <= n; i++) {
            long current = prev1 + prev2;
            prev2 = prev1;
            prev1 = current;
        }
        return prev1;
    }

    // Climbing Stairs - Her adımda 1 veya 2 basamak çıkabilirsin
    static int climbStairs(int n) {
        if (n <= 2) return n;
        int prev2 = 1, prev1 = 2;
        for (int i = 3; i <= n; i++) {
            int current = prev1 + prev2;
            prev2 = prev1;
            prev1 = current;
        }
        return prev1;
    }

    // Longest Common Subsequence
    static int longestCommonSubsequence(String text1, String text2) {
        int m = text1.length(), n = text2.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[m][n];
    }

    // ========================================================================
    // 7. GREEDY ALGORITHM
    // ========================================================================

    // Activity Selection - En fazla aktiviteyi seç (çakışmayan)
    static List<int[]> activitySelection(int[][] activities) {
        // End time'a göre sırala
        Arrays.sort(activities, Comparator.comparingInt(a -> a[1]));

        List<int[]> selected = new ArrayList<>();
        selected.add(activities[0]);
        int lastEnd = activities[0][1];

        for (int i = 1; i < activities.length; i++) {
            if (activities[i][0] >= lastEnd) {
                selected.add(activities[i]);
                lastEnd = activities[i][1];
            }
        }
        return selected;
    }

    // Coin Change - Minimum bozuk para (Greedy sadece bazı para setlerinde çalışır)
    static int coinChangeDP(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;
        for (int coin : coins) {
            for (int i = coin; i <= amount; i++) {
                dp[i] = Math.min(dp[i], dp[i - coin] + 1);
            }
        }
        return dp[amount] > amount ? -1 : dp[amount];
    }

    // ========================================================================
    // DEMO
    // ========================================================================
    public static void main(String[] args) {
        System.out.println("=== Algorithms Demo ===\n");

        // Sorting
        System.out.println("--- 1. Sorting ---");
        int[] arr1 = {64, 34, 25, 12, 22, 11, 90};
        mergeSort(arr1, 0, arr1.length - 1);
        System.out.println("  MergeSort: " + Arrays.toString(arr1));

        int[] arr2 = {64, 34, 25, 12, 22, 11, 90};
        quickSort(arr2, 0, arr2.length - 1);
        System.out.println("  QuickSort: " + Arrays.toString(arr2));

        // Binary Search
        System.out.println("\n--- 2. Binary Search ---");
        int[] sorted = {1, 3, 5, 7, 9, 11, 13, 15};
        System.out.println("  Search 7: index " + binarySearch(sorted, 7));
        System.out.println("  Search 6: index " + binarySearch(sorted, 6));

        // Two Pointers
        System.out.println("\n--- 3. Two Pointers ---");
        int[] tpResult = twoSumSorted(new int[]{2, 7, 11, 15}, 9);
        System.out.println("  Two Sum Sorted [2,7,11,15] target=9: " + Arrays.toString(tpResult));
        System.out.println("  Palindrome 'racecar': " + isPalindrome("racecar"));

        // Sliding Window
        System.out.println("\n--- 4. Sliding Window ---");
        System.out.println("  Max sum subarray k=3: " + maxSumSubarray(new int[]{2, 1, 5, 1, 3, 2}, 3));
        System.out.println("  Longest substring w/o repeat 'abcabcbb': " +
                longestSubstringWithoutRepeating("abcabcbb"));

        // HashMap Tricks
        System.out.println("\n--- 5. HashMap Tricks ---");
        int[] tsResult = twoSum(new int[]{2, 7, 11, 15}, 9);
        System.out.println("  Two Sum: " + Arrays.toString(tsResult));
        System.out.println("  Anagram 'listen'/'silent': " + isAnagram("listen", "silent"));
        System.out.println("  Top 2 frequent [1,1,1,2,2,3]: " + topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2));

        // Dynamic Programming
        System.out.println("\n--- 6. Dynamic Programming ---");
        System.out.println("  Fibonacci(50) memo: " + fibMemo(50, new HashMap<>()));
        System.out.println("  Fibonacci(50) tab: " + fibTab(50));
        System.out.println("  Climb stairs(5): " + climbStairs(5));
        System.out.println("  LCS 'abcde'/'ace': " + longestCommonSubsequence("abcde", "ace"));

        // Greedy
        System.out.println("\n--- 7. Greedy ---");
        int[][] activities = {{1, 3}, {2, 5}, {3, 6}, {5, 7}, {6, 8}, {8, 9}};
        var selected = activitySelection(activities);
        System.out.println("  Selected activities: " + selected.stream()
                .map(a -> "[" + a[0] + "," + a[1] + "]").collect(Collectors.joining(", ")));

        System.out.println("  Coin change [1,5,10,25] amount=36: " +
                coinChangeDP(new int[]{1, 5, 10, 25}, 36));
    }
}

