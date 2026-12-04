package kpt.core.data.constant.impl

import kpt.core.model.constant.Constant
import kpt.core.database.constant.entity.ConstantEntity

fun ConstantEntity.toDomain(): Constant=
    Constant(
        id = id,
        name = name,
        caption = caption,
        type = type
    )
