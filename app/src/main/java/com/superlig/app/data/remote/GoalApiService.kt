package com.superlig.app.data.remote

import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * GOAL API v1 REST servisi (https://api.goal-api.com/v1/).
 * Yanıtların esnek ve çökmesiz ayrıştırılabilmesi için JsonElement döner.
 */
interface GoalApiService {

    @GET("leagues/{leagueId}")
    suspend fun getLeague(
        @Path("leagueId") leagueId: String
    ): Response<JsonElement>

    @GET("standings/{leagueId}")
    suspend fun getStandings(
        @Path("leagueId") leagueId: String
    ): Response<JsonElement>

    @GET("leagues/{leagueId}/standings")
    suspend fun getLeagueStandingsFallback(
        @Path("leagueId") leagueId: String
    ): Response<JsonElement>

    @GET("leagues/{leagueId}/fixtures")
    suspend fun getLeagueFixtures(
        @Path("leagueId") leagueId: String,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<JsonElement>

    @GET("leagues/{leagueId}/results")
    suspend fun getLeagueResults(
        @Path("leagueId") leagueId: String,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<JsonElement>

    @GET("leagues/{leagueId}/top-scorers")
    suspend fun getTopScorers(
        @Path("leagueId") leagueId: String,
        @Query("limit") limit: Int = 10
    ): Response<JsonElement>

    @GET("teams")
    suspend fun getTeamsByLeague(
        @Query("leagueId") leagueId: String,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<JsonElement>

    @GET("leagues/{leagueId}/teams")
    suspend fun getLeagueTeams(
        @Path("leagueId") leagueId: String,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<JsonElement>
}
