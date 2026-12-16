package com.example.alertas.repository

import com.example.alertas.model.Alerta
import org.springframework.data.jpa.repository.JpaRepository

interface AlertaRepository : JpaRepository<Alerta, String>
