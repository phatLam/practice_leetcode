package com.phat.democompose

/**
 * LeetCode: Maximum Average Subarray I
 */
class MaximumAverageSubarrayI {
    fun solution(nums: IntArray, k: Int): Double {

        var sum = 0

        for (pos in 0 until k){
            sum += nums[pos]
        }
        var maxSum = sum
//        val kArr = mutableListOf<Int>()
//        for -> check arraay[k], tinh avegrate, so so sanh nhát
        for (pos in k until nums.size) {
            sum = sum - nums[pos -k] + nums[pos]
            maxSum = sum.coerceAtLeast(maxSum)

        }
        return maxSum / k.toDouble()
    }
}
