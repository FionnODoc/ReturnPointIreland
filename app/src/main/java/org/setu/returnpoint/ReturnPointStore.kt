package org.setu.returnpoint

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class ReturnPointStore(private val file: File) {
    private val points = ArrayList<ReturnPoint>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    private fun load() {
        if (!file.exists()) return

        val type = object : TypeToken<ArrayList<ReturnPoint>>() {}.type

        val loaded: ArrayList<ReturnPoint> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        points.clear()
        points.addAll(loaded)

        lastId.set(points.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(points))
    }

    fun findAll(): List<ReturnPoint> {
        return points
    }

    fun findOne(id: Long): ReturnPoint? {
        return points.find { p -> p.id == id }
    }

    fun create(point: ReturnPoint) {
        points.add(point.copy(id = lastId.incrementAndGet()))
        save()
    }

    fun update(point: ReturnPoint): Boolean {
        val index = points.indexOfFirst { p -> p.id == point.id }
        if (index == -1) {
            return false
        }
        points[index] = point
        save()
        return true
    }

    fun delete(id: Long): Boolean {
        val removed = points.removeAll { p -> p.id == id }
        if (removed) {
            save()
        }
        return removed
    }

    fun deleteAll() {
        points.clear()
        save()
    }
}
