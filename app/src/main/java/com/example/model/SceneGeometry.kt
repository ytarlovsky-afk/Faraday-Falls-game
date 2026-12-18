package com.example.model

import kotlin.math.max
import kotlin.math.min

/**
 * Pure image-anchored coordinate geometry, natural aspect-ratio catalog,
 * dialogue collision-avoidance placement, and hotspot overlap/bounds diagnostics.
 *
 * All hotspot coordinates are strictly anchored to the natural pixel dimensions
 * of their corresponding background artwork (normalized 0f..1f), so zooming,
 * panning, resizing, orientation changes, and letterboxing never cause drift.
 */
data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    val area: Float get() = width * height
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f

    fun intersectionArea(other: NormalizedRect): Float {
        val ix = min(right, other.right) - max(left, other.left)
        val iy = min(bottom, other.bottom) - max(top, other.top)
        return if (ix > 0f && iy > 0f) ix * iy else 0f
    }

    fun isWithinImageBounds(tolerance: Float = 0.015f): Boolean =
        left >= -tolerance && top >= -tolerance && right <= 1f + tolerance && bottom <= 1f + tolerance
}

data class ViewportRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    val area: Float get() = width * height

    fun intersectionArea(other: ViewportRect): Float {
        val ix = min(right, other.right) - max(left, other.left)
        val iy = min(bottom, other.bottom) - max(top, other.top)
        return if (ix > 0f && iy > 0f) ix * iy else 0f
    }
}

enum class DialogueDockZone {
    TOP,
    BOTTOM,
    COLLAPSED_CORNER
}

data class SceneImageSize(
    val widthPx: Int,
    val heightPx: Int
) {
    val aspectRatio: Float get() = widthPx.toFloat() / heightPx.toFloat()
}

data class HotspotAuditIssue(
    val hotspotId: String,
    val otherHotspotId: String?,
    val reason: String
)

object SceneGeometry {

    // Exact natural pixel dimensions measured directly from res/drawable-nodpi/img_*.jpg
    val EXTERIOR_HOUSE_SIZE = SceneImageSize(1448, 1086)
    val PORCH_SIZE = SceneImageSize(1672, 941)
    val MUDROOM_SIZE = SceneImageSize(1536, 1024)
    val LIVING_HEARTH_SIZE = SceneImageSize(1448, 1086)
    val KITCHEN_PANTRY_SIZE = SceneImageSize(1672, 941)
    val GREAT_ROOM_SIZE = SceneImageSize(1672, 941)
    val KIDS_AURORA_SIZE = SceneImageSize(1670, 942)
    val KIDS_STARS_SIZE = SceneImageSize(1672, 941)
    val KIDS_BATH_SIZE = SceneImageSize(1672, 941)
    val MASTER_SUITE_SIZE = SceneImageSize(1671, 941)
    val BUILDING_EXTERIOR_SIZE = SceneImageSize(1376, 768)
    val APOTHECARY_SIZE = SceneImageSize(1448, 1086)
    val FARADAY_ACADEMY_SIZE = SceneImageSize(1448, 1086)
    val STANDARD_WIDE_ROOM_SIZE = SceneImageSize(1672, 941)
    val MAIN_STREET_SIZE = SceneImageSize(1672, 941)
    val WORLD_MAP_SIZE = SceneImageSize(1920, 1080)

    fun activeImageSize(
        roomId: RoomId,
        viewingBuildingExterior: Boolean,
        smartHouseView: SmartHouseView = SmartHouseView.LIVING_HEARTH,
        kidsWingSubRoom: KidsWingSubRoom = KidsWingSubRoom.AURORA_LAB
    ): SceneImageSize {
        if (viewingBuildingExterior) {
            return when (roomId) {
                RoomId.RISING_SPOON,
                RoomId.GRAVY_TRAIN,
                RoomId.APOTHECARY,
                RoomId.CLOCKWORK_MERCANTILE -> BUILDING_EXTERIOR_SIZE
                else -> STANDARD_WIDE_ROOM_SIZE
            }
        }
        return when (roomId) {
            RoomId.EXTERIOR -> EXTERIOR_HOUSE_SIZE
            RoomId.PORCH -> PORCH_SIZE
            RoomId.MUDROOM -> MUDROOM_SIZE
            RoomId.SMART_HOUSE -> when (smartHouseView) {
                SmartHouseView.LIVING_HEARTH,
                SmartHouseView.UPSTAIRS_HALLWAY -> LIVING_HEARTH_SIZE
                SmartHouseView.KITCHEN_PANTRY -> KITCHEN_PANTRY_SIZE
                SmartHouseView.GREAT_ROOM -> GREAT_ROOM_SIZE
            }
            RoomId.KIDS_WING -> when (kidsWingSubRoom) {
                KidsWingSubRoom.AURORA_LAB -> KIDS_AURORA_SIZE
                KidsWingSubRoom.STARRY_NEST -> KIDS_STARS_SIZE
                KidsWingSubRoom.OCEAN_BATHROOM -> KIDS_BATH_SIZE
            }
            RoomId.MASTER_SUITE -> MASTER_SUITE_SIZE
            RoomId.MAIN_STREET -> MAIN_STREET_SIZE
            RoomId.APOTHECARY -> APOTHECARY_SIZE
            RoomId.FARADAY_ACADEMY -> FARADAY_ACADEMY_SIZE
            RoomId.RISING_SPOON,
            RoomId.GRAVY_TRAIN,
            RoomId.CLOCKWORK_MERCANTILE,
            RoomId.LITTLE_SPROUTS_DEPOT,
            RoomId.SLEDDING_HILL,
            RoomId.SECRET_LAB -> STANDARD_WIDE_ROOM_SIZE
        }
    }

    fun activeAspectRatio(
        roomId: RoomId,
        viewingBuildingExterior: Boolean,
        smartHouseView: SmartHouseView = SmartHouseView.LIVING_HEARTH,
        kidsWingSubRoom: KidsWingSubRoom = KidsWingSubRoom.AURORA_LAB
    ): Float = activeImageSize(
        roomId = roomId,
        viewingBuildingExterior = viewingBuildingExterior,
        smartHouseView = smartHouseView,
        kidsWingSubRoom = kidsWingSubRoom
    ).aspectRatio

    /**
     * Computes exact base rendered size (width, height) of the artwork inside a viewport,
     * preserving [imageAspectRatio] identically with zero silent cropping.
     * When [fillViewport] is true, the image fills the smaller axis (so the user can pan
     * across the wider axis); when false, it letterboxes cleanly inside the viewport.
     */
    fun computeBaseSceneSize(
        viewportWidth: Float,
        viewportHeight: Float,
        imageAspectRatio: Float,
        fillViewport: Boolean
    ): Pair<Float, Float> {
        if (viewportWidth <= 0f || viewportHeight <= 0f || imageAspectRatio <= 0f) {
            return Pair(0f, 0f)
        }
        val viewportAspect = viewportWidth / viewportHeight
        return if (fillViewport) {
            if (viewportAspect < imageAspectRatio) {
                Pair(viewportHeight * imageAspectRatio, viewportHeight)
            } else {
                Pair(viewportWidth, viewportWidth / imageAspectRatio)
            }
        } else {
            if (viewportAspect > imageAspectRatio) {
                Pair(viewportHeight * imageAspectRatio, viewportHeight)
            } else {
                Pair(viewportWidth, viewportWidth / imageAspectRatio)
            }
        }
    }

    fun hotspotToNormalizedRect(hotspot: Hotspot): NormalizedRect = NormalizedRect(
        left = hotspot.normX - hotspot.normWidth * 0.5f,
        top = hotspot.normY - hotspot.normHeight * 0.5f,
        right = hotspot.normX + hotspot.normWidth * 0.5f,
        bottom = hotspot.normY + hotspot.normHeight * 0.5f
    )

    /**
     * Projects an image-normalized rect into viewport pixel coordinates, sharing the
     * exact centered scale + translation transform applied to the artwork layer.
     */
    fun projectToViewport(
        rect: NormalizedRect,
        baseWidth: Float,
        baseHeight: Float,
        viewportWidth: Float,
        viewportHeight: Float,
        scale: Float = 1f,
        offsetX: Float = 0f,
        offsetY: Float = 0f
    ): ViewportRect {
        val scaledW = baseWidth * scale
        val scaledH = baseHeight * scale
        val originX = (viewportWidth - scaledW) * 0.5f + offsetX
        val originY = (viewportHeight - scaledH) * 0.5f + offsetY
        return ViewportRect(
            left = originX + rect.left * scaledW,
            top = originY + rect.top * scaledH,
            right = originX + rect.right * scaledW,
            bottom = originY + rect.bottom * scaledH
        )
    }

    /**
     * Selects an unobstructed docking zone (TOP, BOTTOM, or COLLAPSED_CORNER) for floating
     * dialogue cards so active/required/hinted scene objects are never buried beneath text.
     */
    fun computeDialogueDockZone(
        protectedHotspots: List<Hotspot>,
        viewportWidth: Float,
        viewportHeight: Float,
        baseWidth: Float,
        baseHeight: Float,
        scale: Float = 1f,
        offsetX: Float = 0f,
        offsetY: Float = 0f,
        topHudReservePx: Float = viewportHeight * 0.14f,
        bottomTrayReservePx: Float = viewportHeight * 0.16f
    ): DialogueDockZone {
        if (viewportWidth <= 0f || viewportHeight <= 0f || protectedHotspots.isEmpty()) {
            return DialogueDockZone.BOTTOM
        }
        val cardWidth = min(viewportWidth * 0.92f, 540f.coerceAtMost(viewportWidth))
        val cardHeight = (viewportHeight * 0.24f).coerceIn(110f, 210f)
        val cardLeft = (viewportWidth - cardWidth) * 0.5f
        val cardRight = cardLeft + cardWidth

        val topCandidate = ViewportRect(
            left = cardLeft,
            top = topHudReservePx,
            right = cardRight,
            bottom = (topHudReservePx + cardHeight).coerceAtMost(viewportHeight)
        )
        val bottomCandidate = ViewportRect(
            left = cardLeft,
            top = (viewportHeight - bottomTrayReservePx - cardHeight).coerceAtLeast(0f),
            right = cardRight,
            bottom = (viewportHeight - bottomTrayReservePx).coerceAtLeast(0f)
        )

        val projected = protectedHotspots.map { spot ->
            projectToViewport(
                rect = hotspotToNormalizedRect(spot),
                baseWidth = baseWidth,
                baseHeight = baseHeight,
                viewportWidth = viewportWidth,
                viewportHeight = viewportHeight,
                scale = scale,
                offsetX = offsetX,
                offsetY = offsetY
            )
        }

        val bottomOverlap = projected.sumOf { it.intersectionArea(bottomCandidate).toDouble() }.toFloat()
        val topOverlap = projected.sumOf { it.intersectionArea(topCandidate).toDouble() }.toFloat()

        if (bottomOverlap <= 1f) return DialogueDockZone.BOTTOM
        if (topOverlap <= 1f) return DialogueDockZone.TOP

        val totalProtectedArea = projected.sumOf { it.area.toDouble() }.toFloat().coerceAtLeast(1f)
        val bestOverlap = min(bottomOverlap, topOverlap)
        // If even the better dock covers >45% of the required target area on a tiny screen,
        // collapse to a compact unobtrusive corner pill so the player can tap the object freely.
        if (bestOverlap / totalProtectedArea > 0.45f && viewportHeight < 520f) {
            return DialogueDockZone.COLLAPSED_CORNER
        }
        return if (topOverlap < bottomOverlap) DialogueDockZone.TOP else DialogueDockZone.BOTTOM
    }

    /**
     * Audits a room's hotspots for out-of-bounds coordinates or excessive overlap
     * (>38% of the smaller hotspot's area). Used by both Debug Mode and automated tests.
     */
    fun auditHotspots(hotspots: List<Hotspot>, maxOverlapRatio: Float = 0.38f): List<HotspotAuditIssue> {
        val issues = mutableListOf<HotspotAuditIssue>()
        val rects = hotspots.map { it to hotspotToNormalizedRect(it) }

        rects.forEach { (spot, rect) ->
            if (!rect.isWithinImageBounds()) {
                issues += HotspotAuditIssue(
                    hotspotId = spot.id,
                    otherHotspotId = null,
                    reason = "Out of image bounds (${(rect.left * 100).toInt()}..${(rect.right * 100).toInt()}%, ${(rect.top * 100).toInt()}..${(rect.bottom * 100).toInt()}%)"
                )
            }
            if (spot.normWidth < 0.04f || spot.normHeight < 0.04f) {
                issues += HotspotAuditIssue(
                    hotspotId = spot.id,
                    otherHotspotId = null,
                    reason = "Hitbox too tiny (${(spot.normWidth * 100).toInt()}x${(spot.normHeight * 100).toInt()}%)"
                )
            }
        }

        for (i in rects.indices) {
            val (spotA, rectA) = rects[i]
            for (j in i + 1 until rects.size) {
                val (spotB, rectB) = rects[j]
                // Scattered mudroom pickups rest intentionally on top of floor/hook drop zones until collected.
                val isMudroomPickupVsDrop =
                    (spotA.kind is HotspotKind.MudroomPickup && spotB.kind is HotspotKind.MudroomDropTarget) ||
                        (spotB.kind is HotspotKind.MudroomPickup && spotA.kind is HotspotKind.MudroomDropTarget)
                if (isMudroomPickupVsDrop) continue
                val inter = rectA.intersectionArea(rectB)
                if (inter <= 0f) continue
                val minArea = min(rectA.area, rectB.area).coerceAtLeast(0.0001f)
                val ratio = inter / minArea
                if (ratio > maxOverlapRatio) {
                    issues += HotspotAuditIssue(
                        hotspotId = spotA.id,
                        otherHotspotId = spotB.id,
                        reason = "Overlaps '${spotB.id}' by ${(ratio * 100).toInt()}%"
                    )
                }
            }
        }
        return issues
    }
}
