/*
 * Copyright (c) 2023-2026, the Igdbclient project authors and contributors. Please see the AUTHORS file
 * for details. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
 * SPDX-License-Identifier: Apache-2.0
 */

package at.released.igdbclient.ktor

import at.released.igdbclient.IgdbClient
import at.released.igdbclient.IgdbEndpoint
import at.released.igdbclient.IgdbEndpoint.Companion.countEndpoint
import at.released.igdbclient.apicalypse.apicalypseQuery
import at.released.igdbclient.auth.twitch.InMemoryTwitchTokenStorage
import at.released.igdbclient.auth.twitch.TwitchTokenPayload
import at.released.igdbclient.dsl.field.field
import at.released.igdbclient.executeOrThrow
import at.released.igdbclient.getAwardEntries
import at.released.igdbclient.getAwardSeries
import at.released.igdbclient.getCollectionMembershipTypes
import at.released.igdbclient.getCollectionMemberships
import at.released.igdbclient.getCollectionRelationTypes
import at.released.igdbclient.getCollectionRelations
import at.released.igdbclient.getCollectionTypes
import at.released.igdbclient.getCompanies
import at.released.igdbclient.getCovers
import at.released.igdbclient.getEventLogos
import at.released.igdbclient.getEventNetworks
import at.released.igdbclient.getEvents
import at.released.igdbclient.getGameTimeToBeat
import at.released.igdbclient.getGames
import at.released.igdbclient.getLogos
import at.released.igdbclient.getNetworkTypes
import at.released.igdbclient.getPopularityPrimitives
import at.released.igdbclient.getPopularityTypes
import at.released.igdbclient.getReports
import at.released.igdbclient.ktor.integration.IgdbKtorLogger
import at.released.igdbclient.library.test.TestingLoggers
import at.released.igdbclient.library.test.jupiter.MainCoroutineExtension
import at.released.igdbclient.model.AwardEntry
import at.released.igdbclient.model.AwardSeries
import at.released.igdbclient.model.CollectionMembership
import at.released.igdbclient.model.CollectionMembershipType
import at.released.igdbclient.model.CollectionRelation
import at.released.igdbclient.model.CollectionType
import at.released.igdbclient.model.Company
import at.released.igdbclient.model.Cover
import at.released.igdbclient.model.Event
import at.released.igdbclient.model.EventLogo
import at.released.igdbclient.model.EventNetwork
import at.released.igdbclient.model.Game
import at.released.igdbclient.model.Logo
import at.released.igdbclient.model.NetworkType
import at.released.igdbclient.model.PopularityPrimitive
import at.released.igdbclient.model.PopularityType
import at.released.igdbclient.model.Report
import at.released.igdbclient.multiquery
import at.released.igdbclient.scheme.field.PopularityPrimitiveField
import io.kotest.inspectors.forAtLeastOne
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeSingle
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.ints.shouldBePositive
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank
import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable
import org.junit.jupiter.api.extension.RegisterExtension
import java.util.Properties
import kotlin.time.Duration.Companion.seconds

@EnabledIfEnvironmentVariable(named = "MANUAL", matches = ".+", disabledReason = "Only for manual execution")
class RealKtorNetworkTestClient {
    val logger = TestingLoggers.consoleLogger.withTag("RealNetworkTestClient")

    @JvmField
    @RegisterExtension
    var coroutinesExt: MainCoroutineExtension = MainCoroutineExtension()
    val testTokenProperties = TestTokenProperties.loadFromResources()
    private val ktorHttpClient: HttpClient = HttpClient(Java) {
        install(Logging) {
            logger = IgdbKtorLogger()
            level = LogLevel.INFO
        }
    }
    private val client = IgdbClient(IgdbKtorEngine) {
        userAgent = "igdbclient/1.0.0-alpha1"

        httpClient {
            this.httpClient = ktorHttpClient
        }

        twitchAuth {
            clientId = testTokenProperties.clientId!!
            clientSecret = testTokenProperties.clientSecret!!
            storage = InMemoryTwitchTokenStorage(
                token = TwitchTokenPayload(testTokenProperties.token!!),
            )
        }

        headers {
            set("Header1", "testHeader")
            append("Header2", "testHeader2")
        }

        retryPolicy {
            maxRequestRetries = 100
            initialDelay = 10.seconds
        }
    }

    @Test
    fun executeRequest() = runBlocking {
        val response = client.getGames {
            search("Diablo")
            fields("id")
            limit(2)
        }
        logger.i { "responses: $response" }

        response.games shouldHaveSize 2

        val response2 = client.getGames {
            search("War cRaft")
            fields("id")
            limit(1)
        }

        response2.games shouldHaveSize 1

        Unit
    }

    @Test
    fun executeManySimultaneousRequests() = runBlocking {
        val responses = (1..40).map {
            async {
                client.getGames {
                    search("Diablo $it")
                    fields(Game.field.all)
                    limit(1)
                }
            }
        }.awaitAll()

        logger.i { "responses: $responses" }
    }

    @Test
    fun testMultiQuery() = runBlocking {
        val response = client.multiquery {
            query(IgdbEndpoint.PLATFORM.countEndpoint(), "Count of Platforms") {}
            query(IgdbEndpoint.GAME, "Playstation Games") {
                fields(Game.field.id, Game.field.name, Game.field.genres.name)
                where("platforms !=n ")
                limit(5)
            }
        }

        @Suppress("UNCHECKED_CAST")
        val responseGames: List<Game>? = response[1].results as List<Game>?

        logger.i { "response2: $responseGames" }
    }

    @Test
    fun testCountResponse() = runBlocking {
        val diabloGamesCount = client.executeOrThrow(
            IgdbEndpoint.GAME.countEndpoint(),
            apicalypseQuery {
                fields("*")
                search("Diablo")
            },
        )

        logger.i { "games count: $diabloGamesCount" }
    }

    /**
     * Which awards does IGDB track? Get the name of one recurring award series.
     * Remove `limit(1)` to explore more series.
     *
     * Example response (abridged): `AwardSeries{id=1, name=Golden Joystick Awards}`
     */
    @Test
    fun testAwardSeries() = runBlocking<Unit> {
        val response = client.getAwardSeries {
            fields(AwardSeries.field.name)
            limit(1)
        }
        logger.i { "award series: $response" }

        val series = response.awardseries.shouldBeSingle()
        series.name.shouldNotBeBlank()
    }

    /**
     * Find a game that won an award. Filter entries by `winner = true` and request
     * `game.name` to get the title in the same query.
     *
     * Example response (abridged): `AwardEntry{game=Game{name=Call of Duty 4: Modern Warfare}, winner=true}`
     */
    @Test
    fun testAwardEntries() = runBlocking<Unit> {
        val response = client.getAwardEntries {
            fields(AwardEntry.field.game.name, AwardEntry.field.winner)
            where("winner = true")
            limit(1)
        }
        logger.i { "award entries: $response" }

        val entry = response.awardentries.shouldBeSingle()
        entry.winner.shouldBeTrue()
        entry.game.shouldNotBeNull().name.shouldNotBeBlank()
    }

    @Test
    fun testEventRequests() = runBlocking {
        val events = client.getEvents {
            fields(Event.field.all)
            limit(10)
        }
        logger.i { "events: $events" }

        val eventLogos = client.getEventLogos {
            fields(EventLogo.field.all, EventLogo.field.event.name)
            limit(10)
        }
        logger.i { "event logos: $eventLogos" }

        val eventNetworks = client.getEventNetworks {
            fields(EventNetwork.field.all)
            limit(10)
        }
        logger.i { "event networks : $eventNetworks" }

        val eventNetworksTypes = client.getNetworkTypes {
            fields(NetworkType.field.all)
            limit(100)
        }
        logger.i { "event network types : $eventNetworksTypes" }

        Unit
    }

    /**
     * Find earlier covers of Marvel Rivals. Image type 9 selects historical covers.
     *
     * Example response (abridged): `Cover{image_id=ar57p1, image_type=ImageType{name=Historical cover}}`
     */
    @Test
    fun testHistoricalCovers() = runBlocking<Unit> {
        val covers = client.getCovers {
            fields(Cover.field.image_id, Cover.field.image_type.name)
            where("game = 294041 & image_type = 9")
            limit(5)
        }
        logger.i { "historical covers: $covers" }

        covers.covers.forAtLeastOne { cover ->
            cover.image_id.shouldNotBeBlank()
            cover.image_type?.name shouldBe "Historical cover"
        }
    }

    /**
     * Compare the current and historical League of Legends logos by requesting each logo's image type.
     *
     * Example response (abridged): `Logo{image_id=ar638c, image_type=ImageType{name=Historical logo}}`
     */
    @Test
    fun testGameLogos() = runBlocking<Unit> {
        val logos = client.getLogos {
            fields(Logo.field.image_id, Logo.field.image_type.name)
            where("game = 115")
        }
        logger.i { "game logos: $logos" }

        logos.logos.forAtLeastOne { logo ->
            logo.image_id.shouldNotBeBlank()
            logo.image_type.shouldNotBeNull().name.shouldNotBeBlank()
        }
    }

    /**
     * Find the Steam executable names for Garden of the Atom on Windows and Linux.
     *
     * Example response (abridged): `Executable{name=Garden of the Atom.x86_64, platform=Platform{name=Linux}}`
     */
    @Test
    fun testGameExecutables() = runBlocking<Unit> {
        val executables = Game.field.executables
        val games = client.getGames {
            fields(Game.field.name, executables.name, executables.store, executables.platform.name)
            where("id = 384819")
        }
        logger.i { "game executables: $games" }

        val game = games.games.shouldBeSingle()
        game.executables.forAtLeastOne { file ->
            file.name.shouldNotBeBlank()
            file.platform.shouldNotBeNull().name.shouldNotBeBlank()
        }
    }

    /**
     * Look up Valve's employee count range and the company types recorded in its history.
     *
     * Example response (abridged): `Company{name=Valve, company_size=CompanySize{name=201-500 employees}}`
     */
    @Test
    fun testCompanyProfile() = runBlocking<Unit> {
        val history = Company.field.company_type_histories
        val companies = client.getCompanies {
            fields(Company.field.name, Company.field.company_size.name, history.company_type.name)
            where("id = 56")
        }
        logger.i { "company profile: $companies" }

        val company = companies.companies.shouldBeSingle()
        company.company_size.shouldNotBeNull().name.shouldNotBeBlank()
        company.company_type_histories.forAtLeastOne { record ->
            record.company_type.shouldNotBeNull().name.shouldNotBeBlank()
        }
    }

    /**
     * Find the replacement ID for a duplicate game. Entity type 1 restricts reports to games.
     *
     * Example response (abridged): `Report{target_item_id=147505, report_type=ReportType{name=Duplicate}}`
     */
    @Test
    fun testDuplicateGameReport() = runBlocking<Unit> {
        val reports = client.getReports {
            fields(Report.field.report_type.name, Report.field.target_item_id)
            where("entity_type = 1 & source_item_id = 63983")
        }
        logger.i { "game reports: $reports" }

        reports.reports.forAtLeastOne { report ->
            report.report_type?.name shouldBe "Duplicate"
            report.target_item_id.shouldBePositive()
        }
    }

    @Test
    fun testCollectionTypes() = runBlocking {
        val collectionMemberships = client.getCollectionMemberships {
            fields(CollectionMembership.field.all)
            limit(10)
        }
        logger.i { "collection memberships: $collectionMemberships" }

        val collectionMembershipTypes = client.getCollectionMembershipTypes {
            fields(CollectionMembershipType.field.all)
            limit(10)
        }
        logger.i { "collection membership types: $collectionMembershipTypes" }

        val collectionRelations = client.getCollectionRelations {
            fields(CollectionRelation.field.all)
            limit(10)
        }
        logger.i { "collection relations: $collectionRelations" }

        val collectionRelationTypes = client.getCollectionRelationTypes {
            fields(CollectionMembershipType.field.all)
            limit(10)
        }
        logger.i { "collection relation types: $collectionRelationTypes" }

        val collectionTypes = client.getCollectionTypes {
            fields(CollectionType.field.all)
            limit(10)
        }
        logger.i { "collection types: $collectionTypes" }

        Unit
    }

    @Test
    fun testPopularityPrimitives() = runBlocking {
        val popularityPrimitives = client.getPopularityPrimitives {
            fields(PopularityPrimitive.field.all)
            where("${PopularityPrimitiveField.GAME_ID} = 133236")
        }
        logger.i { "popularity primitives: $popularityPrimitives" }

        val popularityTypes = client.getPopularityTypes {
            fields(PopularityType.field.all)
        }
        logger.i { "popularity types: $popularityTypes" }
    }

    @Test
    fun testGameTimeToBeat() = runBlocking {
        val timeToBeat = client.getGameTimeToBeat {
            fields("*")
            where("${PopularityPrimitiveField.GAME_ID} = 133236")
        }
        logger.i { "timeToBeat: $timeToBeat" }
    }

    class TestTokenProperties(
        val clientId: String?,
        val clientSecret: String?,
        val token: String?,
    ) {
        companion object {
            private const val TEST_TOKEN_PROPERTIES_FILES = "/test_token.properties"
            fun loadFromResources(): TestTokenProperties {
                val stream = TestTokenProperties::class.java.getResourceAsStream(TEST_TOKEN_PROPERTIES_FILES)
                    ?: error("No resource `$TEST_TOKEN_PROPERTIES_FILES`")
                return stream.use {
                    val properties = Properties().apply {
                        load(stream)
                    }
                    TestTokenProperties(
                        clientId = properties.getProperty("client_id"),
                        clientSecret = properties.getProperty("client_secret"),
                        token = properties.getProperty("token"),
                    )
                }
            }
        }
    }
}
