package com.example.se.adapter

import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds

class QuadTree<T>(
    private val bounds: LatLngBounds,
    private val capacity: Int = 4,
    private val maxDepth: Int = 10
) {
    private val points = mutableListOf<Pair<LatLng, T>>()
    private var divided = false
    private var depth = 0

    private var northWest: QuadTree<T>? = null
    private var northEast: QuadTree<T>? = null
    private var southWest: QuadTree<T>? = null
    private var southEast: QuadTree<T>? = null

    constructor(bounds: LatLngBounds, capacity: Int, depth: Int, maxDepth: Int) : this(
        bounds,
        capacity,
        maxDepth
    ) {
        this.depth = depth
    }

    fun insert(point: LatLng, data: T): Boolean {
        if (!bounds.contains(point)) {
            return false
        }

        if (points.size < capacity && !divided) {
            points.add(Pair(point, data))
            return true
        }

        if (!divided && depth < maxDepth) {
            subdivide()
        }

        if (depth >= maxDepth) {
            points.add(Pair(point, data))
            return true
        }

        return northWest!!.insert(point, data) ||
                northEast!!.insert(point, data) ||
                southWest!!.insert(point, data) ||
                southEast!!.insert(point, data)
    }

    private fun subdivide() {
        val center = bounds.center

        val nwBounds = LatLngBounds(
            LatLng(center.latitude, bounds.southwest.longitude),
            LatLng(bounds.northeast.latitude, center.longitude)
        )
        northWest = QuadTree(nwBounds, capacity, depth + 1, maxDepth)

        val neBounds = LatLngBounds(
            LatLng(center.latitude, center.longitude),
            bounds.northeast
        )
        northEast = QuadTree(neBounds, capacity, depth + 1, maxDepth)

        val swBounds = LatLngBounds(
            bounds.southwest,
            LatLng(center.latitude, center.longitude)
        )
        southWest = QuadTree(swBounds, capacity, depth + 1, maxDepth)

        val seBounds = LatLngBounds(
            LatLng(bounds.southwest.latitude, center.longitude),
            LatLng(center.latitude, bounds.northeast.longitude)
        )
        southEast = QuadTree(seBounds, capacity, depth + 1, maxDepth)

        divided = true
        redistributePoints()
    }

    private fun redistributePoints() {
        val pointsCopy = points.toList()
        points.clear()

        for ((p, d) in pointsCopy) {
            insert(p, d)
        }
    }

    fun queryRange(queryBounds: LatLngBounds): List<T> {
        val foundPoints = mutableListOf<T>()

        if (!bounds.overlaps(queryBounds)) {
            return foundPoints
        }

        addMatchingPointsToResult(queryBounds, foundPoints)

        if (divided) {
            foundPoints.addAll(northWest!!.queryRange(queryBounds))
            foundPoints.addAll(northEast!!.queryRange(queryBounds))
            foundPoints.addAll(southWest!!.queryRange(queryBounds))
            foundPoints.addAll(southEast!!.queryRange(queryBounds))
        }

        return foundPoints
    }

    private fun addMatchingPointsToResult(queryBounds: LatLngBounds, result: MutableList<T>) {
        for ((point, data) in points) {
            if (queryBounds.contains(point)) {
                result.add(data)
            }
        }
    }
}

fun LatLngBounds.overlaps(other: LatLngBounds): Boolean {
    return !(
            this.northeast.latitude < other.southwest.latitude ||
                    this.southwest.latitude > other.northeast.latitude ||
                    this.northeast.longitude < other.southwest.longitude ||
                    this.southwest.longitude > other.northeast.longitude
            )
}