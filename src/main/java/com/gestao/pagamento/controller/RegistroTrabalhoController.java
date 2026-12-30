package com.gestao.pagamento.controller;

import com.gestao.pagamento.domain.RegistroTrabalho;
import com.gestao.pagamento.dto.RegistroTrabalhoRequestDto;
import com.gestao.pagamento.dto.RegistroTrabalhoResponseDto;
import com.gestao.pagamento.repository.RegistroTrabalhoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/registros-de-trabalho")
public class RegistroTrabalhoController {
    private RegistroTrabalhoRepository registroTrabalhoRepository;

    public RegistroTrabalhoController(RegistroTrabalhoRepository registroTrabalhoRepository) {
        this.registroTrabalhoRepository = registroTrabalhoRepository;
    }

    @GetMapping
    public ResponseEntity<List<RegistroTrabalhoResponseDto>> listarDiasRegistroDeTrabalho() throws SQLException {
        List<RegistroTrabalho> registroTrabalhos = registroTrabalhoRepository.findAll();
        List<RegistroTrabalhoResponseDto> registroTrabalhoResponseDtos = new ArrayList<>();
        for (RegistroTrabalho registroTrabalho : registroTrabalhos) {
            RegistroTrabalhoResponseDto registroTrabalhoResponseDto = new RegistroTrabalhoResponseDto(
                    registroTrabalho.getId(),
                    registroTrabalho.getData(),
                    registroTrabalho.getValor(),
                    registroTrabalho.getDescricao());
            registroTrabalhoResponseDtos.add(registroTrabalhoResponseDto);
        }
        return ResponseEntity.ok(registroTrabalhoResponseDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistroTrabalhoResponseDto> listarDiaTrabalhadoPorId(@PathVariable long id) throws SQLException {
        Optional<RegistroTrabalho> registroTrabalho = registroTrabalhoRepository.findById(id);
        if (registroTrabalho.isPresent()) {
            RegistroTrabalhoResponseDto registroTrabalhoResponseDto = new RegistroTrabalhoResponseDto(
                    registroTrabalho.get().getId(),
                    registroTrabalho.get().getData(),
                    registroTrabalho.get().getValor(),
                    registroTrabalho.get().getDescricao());
            return ResponseEntity.ok(registroTrabalhoResponseDto);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Void> cadastrarRegistroDeTrabalho(@RequestBody RegistroTrabalhoRequestDto registroTrabalhoRequestDto) throws SQLException {

        RegistroTrabalho registroTrabalho = RegistroTrabalho.criar(
                registroTrabalhoRequestDto.data(),
                registroTrabalhoRequestDto.descricao(),
                registroTrabalhoRequestDto.periodo());

        registroTrabalhoRepository.cadastrarRegistroDeTrabalho(registroTrabalho);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarRegistroDeTrabalhoPorId(@PathVariable long id) throws SQLException {
        int linhasAfetadas = registroTrabalhoRepository.deletarDiaDeTrabalho(id);
        if (linhasAfetadas == 1) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
