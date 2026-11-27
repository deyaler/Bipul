package com.example.util

import com.example.data.model.TreePersonDto
import com.example.data.model.TreeRelationshipDto

data class RelativeItem(
    val id: String,
    val name: String,
    val relationLabel: String
)

data class FamilyTreeViewData(
    val mainPerson: RelativeItem,
    val parents: List<RelativeItem>,
    val spouses: List<RelativeItem>,
    val children: List<RelativeItem>,
    val siblings: List<RelativeItem>,
    val grandparents: List<RelativeItem>,
    val grandchildren: List<RelativeItem>,
    val unclesAunts: List<RelativeItem>,
    val cousins: List<RelativeItem>,
    val niecesNephews: List<RelativeItem>
)

class FamilyGraphEngine(
    val people: Map<String, TreePersonDto>,
    relationships: List<TreeRelationshipDto>
) {
    private data class Edge(val id: String, val label: String, val raw: String)

    private val graph: Map<String, MutableList<Edge>>

    init {
        val mutable = mutableMapOf<String, MutableList<Edge>>()
        for (id in people.keys) {
            mutable[id] = mutableListOf()
        }

        fun connect(from: String, to: String, label: String, raw: String) {
            if (mutable.containsKey(from) && mutable.containsKey(to)) {
                mutable[from]?.add(Edge(to, label, raw))
            }
        }

        for (rel in relationships) {
            val from = rel.from.trim()
            val to = rel.to.trim()
            val type = rel.type.trim().lowercase()
            if (from.isEmpty() || to.isEmpty() || from == to) continue
            if (!people.containsKey(from) || !people.containsKey(to)) continue

            when (type) {
                "father" -> {
                    connect(from, to, "বাবা", "father")
                    connect(to, from, childLabel(from), "child")
                }
                "mother" -> {
                    connect(from, to, "মা", "mother")
                    connect(to, from, childLabel(from), "child")
                }
                "son" -> {
                    connect(from, to, "ছেলে", "child")
                    connect(to, from, parentLabel(from), "parent")
                }
                "daughter" -> {
                    connect(from, to, "মেয়ে", "child")
                    connect(to, from, parentLabel(from), "parent")
                }
                "spouse" -> {
                    connect(from, to, spouseLabel(to), "spouse")
                    connect(to, from, spouseLabel(from), "spouse")
                }
                "brother" -> {
                    connect(from, to, "ভাই", "sibling")
                    connect(to, from, siblingLabel(from), "sibling")
                }
                "sister" -> {
                    connect(from, to, "বোন", "sibling")
                    connect(to, from, siblingLabel(from), "sibling")
                }
            }
        }
        graph = mutable
    }

    private fun gender(id: String): String = people[id]?.gender?.trim()?.lowercase().orEmpty()
    private fun nameOf(id: String): String = people[id]?.name?.ifBlank { "নাম নেই" } ?: "নাম নেই"

    private fun childLabel(id: String): String = when (gender(id)) {
        "male" -> "ছেলে"
        "female" -> "মেয়ে"
        else -> "সন্তান"
    }

    private fun siblingLabel(id: String): String = when (gender(id)) {
        "male" -> "ভাই"
        "female" -> "বোন"
        else -> "ভাই/বোন"
    }

    private fun parentLabel(id: String): String = when (gender(id)) {
        "male" -> "বাবা"
        "female" -> "মা"
        else -> "অভিভাবক"
    }

    private fun spouseLabel(id: String): String = when (gender(id)) {
        "male" -> "স্বামী"
        "female" -> "স্ত্রী"
        else -> "স্বামী/স্ত্রী"
    }

    private fun uniquePeople(items: List<RelativeItem>): List<RelativeItem> {
        val seen = HashSet<String>()
        return items.filter { seen.add(it.id) }
    }

    private fun connections(id: String): List<Edge> = graph[id].orEmpty()

    fun parents(id: String): List<RelativeItem> = uniquePeople(
        connections(id)
            .filter { it.raw in setOf("father", "mother", "parent") }
            .map { RelativeItem(it.id, nameOf(it.id), it.label) }
    )

    fun children(id: String): List<RelativeItem> = uniquePeople(
        connections(id)
            .filter { it.raw == "child" }
            .map { RelativeItem(it.id, nameOf(it.id), it.label) }
    )

    fun spouses(id: String): List<RelativeItem> = uniquePeople(
        connections(id)
            .filter { it.raw == "spouse" }
            .map { RelativeItem(it.id, nameOf(it.id), it.label) }
    )

    fun siblings(id: String): List<RelativeItem> {
        val result = mutableListOf<RelativeItem>()
        connections(id).filter { it.raw == "sibling" }.forEach {
            result.add(RelativeItem(it.id, nameOf(it.id), siblingLabel(it.id)))
        }
        parents(id).forEach { parent ->
            children(parent.id).forEach { child ->
                if (child.id != id) {
                    result.add(RelativeItem(child.id, nameOf(child.id), siblingLabel(child.id)))
                }
            }
        }
        return uniquePeople(result)
    }

    fun grandparents(id: String): List<RelativeItem> {
        val result = mutableListOf<RelativeItem>()
        parents(id).forEach { parent ->
            parents(parent.id).forEach { gp ->
                val g = gender(gp.id)
                val label = when (parent.relationLabel) {
                    "বাবা" -> when (g) {
                        "male" -> "দাদা"
                        "female" -> "দাদি"
                        else -> "দাদা/দাদি"
                    }
                    "মা" -> when (g) {
                        "male" -> "নানা"
                        "female" -> "নানি"
                        else -> "নানা/নানি"
                    }
                    else -> parentLabel(gp.id)
                }
                result.add(RelativeItem(gp.id, nameOf(gp.id), label))
            }
        }
        return uniquePeople(result)
    }

    fun grandchildren(id: String): List<RelativeItem> {
        val result = mutableListOf<RelativeItem>()
        children(id).forEach { child ->
            children(child.id).forEach { gc ->
                val label = when (gender(gc.id)) {
                    "male" -> "নাতি"
                    "female" -> "নাতনি"
                    else -> "নাতি/নাতনি"
                }
                result.add(RelativeItem(gc.id, nameOf(gc.id), label))
            }
        }
        return uniquePeople(result)
    }

    fun unclesAunts(id: String): List<RelativeItem> {
        val result = mutableListOf<RelativeItem>()
        parents(id).forEach { parent ->
            siblings(parent.id).forEach { sibling ->
                val g = gender(sibling.id)
                val label = when (parent.relationLabel) {
                    "বাবা" -> when (g) {
                        "male" -> "চাচা"
                        "female" -> "ফুফু"
                        else -> "চাচা/ফুফু"
                    }
                    "মা" -> when (g) {
                        "male" -> "মামা"
                        "female" -> "খালা"
                        else -> "মামা/খালা"
                    }
                    else -> siblingLabel(sibling.id)
                }
                result.add(RelativeItem(sibling.id, nameOf(sibling.id), label))
            }
        }
        return uniquePeople(result)
    }

    fun cousins(id: String): List<RelativeItem> {
        val result = mutableListOf<RelativeItem>()
        parents(id).forEach { parent ->
            siblings(parent.id).forEach { sibling ->
                children(sibling.id).forEach { child ->
                    val relG = gender(child.id)
                    val sibG = gender(sibling.id)
                    val prefix = when (parent.relationLabel) {
                        "বাবা" -> when (sibG) {
                            "male" -> "চাচাতো"
                            "female" -> "ফুফাতো"
                            else -> "চাচাতো/ফুফাতো"
                        }
                        "মা" -> when (sibG) {
                            "male" -> "মামাতো"
                            "female" -> "খালাতো"
                            else -> "মামাতো/খালাতো"
                        }
                        else -> ""
                    }
                    val suffix = when (relG) {
                        "male" -> " ভাই"
                        "female" -> " বোন"
                        else -> " ভাই/বোন"
                    }
                    result.add(RelativeItem(child.id, nameOf(child.id), (prefix + suffix).trim()))
                }
            }
        }
        return uniquePeople(result)
    }

    fun niecesNephews(id: String): List<RelativeItem> {
        val result = mutableListOf<RelativeItem>()
        siblings(id).forEach { sibling ->
            children(sibling.id).forEach { child ->
                val sg = gender(sibling.id)
                val cg = gender(child.id)
                val label = when (sg) {
                    "male" -> when (cg) {
                        "male" -> "ভাতিজা"
                        "female" -> "ভাতিজি"
                        else -> "ভাতিজা/ভাতিজি"
                    }
                    "female" -> when (cg) {
                        "male" -> "ভাগনে"
                        "female" -> "ভাগনি"
                        else -> "ভাগনে/ভাগনি"
                    }
                    else -> when (cg) {
                        "male" -> "ভাইবোনের ছেলে"
                        "female" -> "ভাইবোনের মেয়ে"
                        else -> "ভাইবোনের সন্তান"
                    }
                }
                result.add(RelativeItem(child.id, nameOf(child.id), label))
            }
        }
        return uniquePeople(result)
    }

    fun buildViewFor(mainId: String): FamilyTreeViewData? {
        if (!people.containsKey(mainId)) return null
        return FamilyTreeViewData(
            mainPerson = RelativeItem(mainId, nameOf(mainId), "Main Person"),
            parents = parents(mainId),
            spouses = spouses(mainId),
            children = children(mainId),
            siblings = siblings(mainId),
            grandparents = grandparents(mainId),
            grandchildren = grandchildren(mainId),
            unclesAunts = unclesAunts(mainId),
            cousins = cousins(mainId),
            niecesNephews = niecesNephews(mainId)
        )
    }
}
