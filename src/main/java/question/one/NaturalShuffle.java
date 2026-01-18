package question.one;

import java.util.*;

public class NaturalShuffle {
    public static void main(String[] args) {
        int[] originalArray = {1, 2, 3, 4, 5, 6};

        System.out.println("原始数组: " + Arrays.toString(originalArray));
        int[] shuffledArray = naturalShuffle(originalArray);
        System.out.println("打乱后: " + Arrays.toString(shuffledArray));
    }

    public static int[] naturalShuffle(int[] array) {
        List<Integer> pool = new ArrayList<>(array.length);
        for (int j : array) {
            pool.add(j);
        }

        int[] result = new int[array.length];
        Random random = new Random();

        for (int i = 0; i < array.length; i++) {
            // 随机选择一个元素
            int randomIndex = random.nextInt(pool.size());
            result[i] = pool.remove(randomIndex);
        }

        return result;
    }
}
