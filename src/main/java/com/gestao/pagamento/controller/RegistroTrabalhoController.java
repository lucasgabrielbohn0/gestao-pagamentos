package com.gestao.pagamento.controller;

import com.gestao.pagamento.domain.RegistroTrabalho;
import com.gestao.pagamento.dto.RegistroTrabalhoResponseDto;
import com.gestao.pagamento.repository.RegistroTrabalhoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@RestController
public class RegistroTrabalhoController {
    private RegistroTrabalhoRepository registroTrabalhoRepository;

    public RegistroTrabalhoController(RegistroTrabalhoRepository registroTrabalhoRepository) {
        this.registroTrabalhoRepository = registroTrabalhoRepository;
    }

    @GetMapping("/registros-de-trabalho")
    public ResponseEntity<List<RegistroTrabalhoResponseDto>> listarDiasRegistroDeTrabalho() throws SQLException {
        List<RegistroTrabalho> registroTrabalhos = registroTrabalhoRepository.findAll();
        List<RegistroTrabalhoResponseDto> registroTrabalhoResponseDtos = new ArrayList<>();
        for (RegistroTrabalho registroTrabalho : registroTrabalhos) {
            RegistroTrabalhoResponseDto registroTrabalhoResponseDto = new RegistroTrabalhoResponseDto (
                    registroTrabalho.getData(),
                    registroTrabalho.getValor(),
                    registroTrabalho.getDescricao());
            registroTrabalhoResponseDtos.add(registroTrabalhoResponseDto);
        }
        return ResponseEntity.ok(registroTrabalhoResponseDtos);
    }
}
