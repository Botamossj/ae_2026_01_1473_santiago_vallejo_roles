package com.pucetec.roles.controllers

import com.pucetec.roles.config.SecurityConfig
import com.pucetec.roles.dto.CreateParkingSpaceRequest
import com.pucetec.roles.dto.EntryRequest
import com.pucetec.roles.dto.ParkingSpaceResponse
import com.pucetec.roles.dto.TicketResponse
import com.pucetec.roles.services.ParkingSpaceService
import com.pucetec.roles.services.TicketService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDateTime

@WebMvcTest(controllers = [ParkingSpaceController::class, TicketController::class])
@Import(SecurityConfig::class)
@AutoConfigureMockMvc
class RoleAuthorizationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var parkingSpaceService: ParkingSpaceService

    @MockitoBean
    private lateinit var ticketService: TicketService

    @MockitoBean
    private lateinit var jwtDecoder: JwtDecoder

    @Test
    fun `GET available es publico y responde 200 sin token`() {
        whenever(parkingSpaceService.getAvailableSpaces()).thenReturn(emptyList())

        mockMvc.perform(get("/parking-spaces/available"))
            .andExpect(status().isOk)
    }

    @Test
    fun `POST parking-spaces sin token responde 401`() {
        mockMvc.perform(
            post("/parking-spaces")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"A1"}""")
        ).andExpect(status().isUnauthorized)
    }

    @Test
    fun `un USER no puede crear espacios y recibe 403`() {
        mockMvc.perform(
            post("/parking-spaces")
                .with(jwt().authorities(SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"A1"}""")
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `un ADMIN si puede crear espacios y recibe 201`() {
        whenever(parkingSpaceService.createSpace(any<CreateParkingSpaceRequest>()))
            .thenReturn(ParkingSpaceResponse(id = 1L, code = "A1", occupied = false))

        mockMvc.perform(
            post("/parking-spaces")
                .with(jwt().authorities(SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"code":"A1"}""")
        ).andExpect(status().isCreated)
    }

    @Test
    fun `un ADMIN no puede registrar entrada y recibe 403`() {
        mockMvc.perform(
            post("/tickets/entry")
                .with(jwt().authorities(SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"plate":"PBA-1234","parkingSpaceId":1}""")
        ).andExpect(status().isForbidden)
    }

    @Test
    fun `un USER si puede registrar entrada y recibe 201`() {
        val response = TicketResponse(
            id = 1L,
            plate = "PBA-1234",
            entryTime = LocalDateTime.now(),
            exitTime = null,
            parkingSpace = ParkingSpaceResponse(id = 1L, code = "A1", occupied = true),
        )
        whenever(ticketService.registerEntry(any<EntryRequest>())).thenReturn(response)

        mockMvc.perform(
            post("/tickets/entry")
                .with(jwt().authorities(SimpleGrantedAuthority("ROLE_USER")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"plate":"PBA-1234","parkingSpaceId":1}""")
        ).andExpect(status().isCreated)
    }
}
