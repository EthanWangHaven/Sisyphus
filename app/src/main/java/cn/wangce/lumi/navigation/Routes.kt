package cn.wangce.lumi.navigation

// 路由：五个一级分区（今日/记录/专注/健康/更多）+ 二级页（编辑/详情/音乐/期待/设置/互动页）
object Routes {
    const val TASKS = "tasks"
    const val JOURNAL = "journal"
    const val HEALTH = "health"
    const val MORE = "more"
    const val NOTES = "notes"
    const val FOCUS = "focus"
    const val MOMENTS = "moments"
    const val SETTINGS = "settings"
    const val MUSIC = "music"
    const val HABITS = "habits"
    const val EXPECTS = "expects"
    const val WORKOUT = "workout"
    // 期待卡片进入页：同 ExpectScreen，但不在 topLevel（隐藏底部导航栏+自下而上转场）
    const val EXPECTS_PAGE = "expects_page"
    // 专注 2.0：互动页（撸宠/吸烟）+ 小票打印页
    const val PET = "pet"
    const val SMOKE = "smoke"
    const val PRINT = "print"
    const val NOTE_EDIT = "note_edit?noteId={noteId}"
    // 瞬间详情页（小红书式大图 + 信息面板）：momentId 定位数据，index 为打开时的图片页码
    const val MOMENT_DETAIL = "moment_detail?momentId={momentId}&index={index}"

    fun noteEdit(noteId: Long): String = "note_edit?noteId=$noteId"

    fun momentDetail(momentId: Long, index: Int): String = "moment_detail?momentId=$momentId&index=$index"

    val topLevel = listOf(TASKS, JOURNAL, FOCUS, HEALTH, MORE)
}
