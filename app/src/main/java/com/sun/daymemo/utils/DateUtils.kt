import com.sun.daymemo.model.Anniversary

/**
 * 兼容性函数，计算距离事件的天数
 * @param targetDate 目标日期，格式：yyyy-MM-dd
 * @param yearly 是否年度重复
 * @param monthly 是否月度重复
 * @param weekly 是否周度重复
 * @return 天数，负数表示已过期
 */
fun calculateDaysRemaining(targetDate: String, yearly: Boolean = false, monthly: Boolean = false, weekly: Boolean = false): Int {
    // 创建一个临时的 Anniversary 对象并调用其方法
    val tempAnniversary = Anniversary(
        id = 0,
        name = "",
        date = targetDate,
        notes = null,
        monthly = monthly,
        yearly = yearly,
        weekly = weekly
    )
    return tempAnniversary.calculateDaysRemaining()
}