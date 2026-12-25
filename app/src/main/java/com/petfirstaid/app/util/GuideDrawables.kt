package com.petfirstaid.app.util

import androidx.annotation.DrawableRes
import com.petfirstaid.app.R

/**
 * Resolves bundled offline vector illustrations for each emergency guide ID.
 */
@DrawableRes
fun firstAidDrawableRes(drawableName: String): Int = when (drawableName) {
    "illus_choking" -> R.drawable.illus_choking
    "illus_snake_bite" -> R.drawable.illus_snake_bite
    "illus_heatstroke" -> R.drawable.illus_heatstroke
    "illus_poisoning" -> R.drawable.illus_poisoning
    "illus_wounds" -> R.drawable.illus_wounds
    else -> R.drawable.ic_pet_first_aid_logo
}
