package br.com.jagucheski.batchstudy.config.job;

import br.com.jagucheski.batchstudy.model.Importacao;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.BindException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class ImportacaoMapper implements FieldSetMapper<Importacao> {

    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public Importacao mapFieldSet(FieldSet fieldSet) throws BindException {
        return Importacao.builder()
                .cpf(fieldSet.readString("cpf"))
                .cliente(fieldSet.readString("cliente"))
                .nascimento(toLocalDate(fieldSet, "nascimento"))
                .evento(fieldSet.readString("evento"))
                .data(toLocalDate(fieldSet, "data"))
                .tipoIngresso(fieldSet.readString("tipoIngresso"))
                .valor(fieldSet.readDouble("valor"))
                .horaImportacao(LocalDateTime.now())
                .build();
    }

    private LocalDate toLocalDate(FieldSet fieldSet, String field) {
        var fieldRead = fieldSet.readString(field);
        if (fieldRead == null) {
            return null;
        }
        return LocalDate.parse(fieldRead, dateFormatter);
    }
}
