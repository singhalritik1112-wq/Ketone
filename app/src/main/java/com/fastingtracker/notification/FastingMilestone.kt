package com.fastingtracker.notification

/**
 * Single source of truth for the 7 metabolic fasting milestones used by
 * Live Alerts and alarm scheduling. Labels, chips, titles and shared info
 * must stay identical to FastingVisuals metabolic stages / strings.xml.
 */
enum class FastingMilestone(val hours: Int) {
    INSULIN_DROP(4),
    OXIDATION(12),
    KETOSIS(16),
    AUTOPHAGY(24),
    SURGE(36),
    RENEWAL(48),
    RESET(72);

    fun label(isChinese: Boolean): String = when (this) {
        INSULIN_DROP -> if (isChinese) "胰岛素下降" else "Insulin Drop"
        OXIDATION    -> if (isChinese) "脂肪氧化" else "Oxidation"
        KETOSIS      -> if (isChinese) "酮症" else "Ketosis"
        AUTOPHAGY    -> if (isChinese) "细胞自噬" else "Autophagy"
        SURGE        -> if (isChinese) "代谢跃升" else "Surge"
        RENEWAL      -> if (isChinese) "深层修复" else "Renewal"
        RESET        -> if (isChinese) "免疫重启" else "Reset"
    }

    fun description(isChinese: Boolean): String = when (this) {
        INSULIN_DROP -> if (isChinese) "上一餐已消化，血糖平稳回落，胰岛素即将下降，身体开始动用储存糖原供能。" else "Your last meal is done digesting and blood sugar is settling down. Insulin drops next as your body starts using stored sugar for energy."
        OXIDATION    -> if (isChinese) "储存的糖原快用完了，身体正切换到燃烧脂肪供能。" else "Stored sugar is running low, so your body is switching over to burn fat for energy."
        KETOSIS      -> if (isChinese) "身体正把脂肪转化为酮体供大脑使用，饥饿感通常会下降，专注力更稳定。" else "Your body is turning fat into ketones to fuel your brain. Hunger usually drops and focus gets steadier from here."
        AUTOPHAGY    -> if (isChinese) "断食满一天——细胞开始清理模式，分解并回收老旧受损的部分。" else "A full day in—your cells are starting cleanup mode, breaking down and recycling old, worn-out parts."
        SURGE        -> if (isChinese) "糖原清空后，脂肪燃烧与细胞清理一同加速，生长激素上升以保护肌肉。" else "With sugar cleared out, fat burning and cell cleanup speed up together while growth hormone rises to protect your muscle."
        RENEWAL      -> if (isChinese) "生长激素接近峰值，身体专注于深度修复、降低炎症与恢复。" else "Growth hormone is near its peak. Your body focuses on deep repair, lower inflammation, and recovery."
        RESET        -> if (isChinese) "身体正在清除较老的免疫细胞，以便恢复进食后生成新的免疫细胞。" else "Your body is clearing out older immune cells so it can build fresh ones once you eat again."
    }

    companion object {
        fun fromHours(hours: Int): FastingMilestone? = entries.find { it.hours == hours }
        fun getNextMilestone(currentHours: Int): FastingMilestone? = entries.firstOrNull { it.hours > currentHours }
    }
}
