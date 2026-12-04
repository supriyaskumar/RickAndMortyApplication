package com.example.rickandmorty.domain.model

import androidx.compose.runtime.Immutable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// Models for the Rick and Morty API responses. Moshi generates a JSON adapter for each class
// (`@JsonClass`), and `@Immutable` tells Compose the values never change after creation.
// Every field is nullable because the API may omit any of them.

/** One page of search results from `GET character?name=…`. */
@Immutable
@JsonClass(generateAdapter = true)
data class Characters(

	@Json(name="results")
	val results: List<Character?>? = emptyList(),

	@Json(name="info")
	val info: Info? = null
)

/** Where a character comes from. */
@Immutable
@JsonClass(generateAdapter = true)
data class Origin(

	@Json(name="name")
	val name: String? = "",

	@Json(name="url")
	val url: String? = ""
)

/** A single character, as returned in search results and by `GET character/{id}`. */
@Immutable
@JsonClass(generateAdapter = true)
data class Character(

	@Json(name="image")
	val image: String? = "",

	@Json(name="gender")
	val gender: String? = "",

	@Json(name="species")
	val species: String? = "",

	// ISO-8601 UTC timestamp of when the character was added to the API's database.
	@Json(name="created")
	val created: String? = null,

	@Json(name="origin")
	val origin: Origin? = null,

	@Json(name="name")
	val name: String? = "",

	@Json(name="location")
	val location: Location? = null,

	// URLs of the episodes the character appears in.
	@Json(name="episode")
	val episode: List<String?>? = emptyList(),

	@Json(name="id")
	val id: Int? = 0,

	// Sub-species or variant; an empty string for most characters.
	@Json(name="type")
	val type: String? = "",

	@Json(name="url")
	val url: String? = "",

	// "Alive", "Dead" or "unknown".
	@Json(name="status")
	val status: String? = ""
)

/** Paging details for a search. [next] and [prev] are page URLs, or null at either end. */
@Immutable
@JsonClass(generateAdapter = true)
data class Info(

	@Json(name="next")
	val next: String? = null,

	@Json(name="pages")
	val pages: Int? = 0,

	@Json(name="prev")
	val prev: String? = null,

	@Json(name="count")
	val count: Int? = 0
)

/** The character's last known location. */
@Immutable
@JsonClass(generateAdapter = true)
data class Location(

	@Json(name="name")
	val name: String? = "",

	@Json(name="url")
	val url: String? = ""
)
