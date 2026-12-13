package com.example.tutor.workspace

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.navigation.NavController
import com.example.tutor.R

internal fun View.dp(value: Int): Int =
    (value * resources.displayMetrics.density + 0.5f).toInt()

internal fun ConstraintLayout.showRows(rows: List<View>, spacing: Int = 0) {
    removeAllViews()
    rows.forEach { row ->
        row.id = View.generateViewId()
        addView(row)
    }

    val constraints = ConstraintSet()
    constraints.clone(this)
    rows.forEachIndexed { index, row ->
        val previous = rows.getOrNull(index - 1)
        constraints.connect(
            row.id,
            ConstraintSet.TOP,
            previous?.id ?: ConstraintSet.PARENT_ID,
            if (previous == null) ConstraintSet.TOP else ConstraintSet.BOTTOM,
            if (previous == null) 0 else dp(spacing)
        )
        constraints.connect(row.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
        constraints.connect(row.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
    }
    constraints.applyTo(this)
}

internal fun NavController.isMentorWorkspace(): Boolean =
    runCatching { getBackStackEntry(R.id.mentorQuestionnaireSuccessFragment) }.isSuccess
