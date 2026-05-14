package br.com.jagucheski.batchstudy.config.job;

import br.com.jagucheski.batchstudy.model.Importacao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Configuration
public class ImportacaoJobConfiguration {

    private final PlatformTransactionManager transactionManager;

    public ImportacaoJobConfiguration(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Bean
    public Job job(Step passoInicial, JobRepository jobRepository) {
        return new JobBuilder("geracao-tickets", jobRepository)
                .start(passoInicial)
                .next(moverArquivosImportador(jobRepository))
                .incrementer(new RunIdIncrementer())
                .build();
    }

    @Bean
    public Step passoInicial(ItemReader<Importacao> reader, ItemWriter<Importacao> writer, JobRepository jobRepository) {
        return new StepBuilder("passo-inicial", jobRepository)
                .<Importacao, Importacao>chunk(200)
                .reader(reader)
                .processor(processor())
                .writer(writer)
                .faultTolerant()
                    .skip(FlatFileParseException.class)  // pula linha mal formatada
                    .skipLimit(10)
                    .retry(TransientDataAccessException.class) // retry em falha temporária de banco
                    .retryLimit(3)
                .build();
    }

    @Bean
    public ItemReader<Importacao> reader() {
        return new FlatFileItemReaderBuilder<Importacao>()
                .name("leitura-csv")
                .resource(new FileSystemResource("files/dados.csv"))
                .comments("--")                                              //Ignora linhas que comecam com --
                .delimited()
                .delimiter(";")                                              //Necessario colocar o delimiter quando é diferente de vírgula
                .names("cpf", "cliente", "nascimento", "evento", "data", "tipoIngresso", "valor")
                .fieldSetMapper(new ImportacaoMapper())
                .build();
    }

    @Bean
    public ItemWriter<Importacao> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Importacao>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO importacao (cpf, cliente, nascimento, evento, data, tipo_ingresso, valor, hora_importacao, taxa_adm)
                              VALUES (:cpf, :cliente, :nascimento, :evento, :data, :tipoIngresso, :valor, :horaImportacao, :taxaAdm)""")
                .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
                .build();
    }

    /**
     * Criar processos e adiciona setTaxaAdm
     **/
    @Bean
    public ImportacaoProcessor processor() {
        return new ImportacaoProcessor();
    }

    @Bean
    public Step moverArquivosImportador(JobRepository jobRepository) {
        return new StepBuilder("mover-arquivo", jobRepository)
                .tasklet(moverArquivosTasklet(), transactionManager)
                .build();
    }

    @Bean
    public Tasklet moverArquivosTasklet() {
        return (contribution, chunckContext) -> {
            File pastaOrigem = new File("files");
            File pastaDestino = new File("imported-files");

            if (!pastaDestino.exists()) {
                pastaDestino.mkdirs();
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
            String dataHora = LocalDateTime.now().format(formatter);

            File[] arquivos = pastaOrigem.listFiles((dir, name) -> name.endsWith(".csv"));
            if (arquivos != null) {
                for (File arquivo : arquivos) {
                    String nomeComData = arquivo.getName().replace(".csv", "_" + dataHora + ".csv");
                    File arquivoDestino = new File(pastaDestino, nomeComData);
                    if (arquivo.renameTo(arquivoDestino)) {
                        log.info("Arquivo movido: " + nomeComData);
                    } else {
                        throw new FileNotFoundException("Não foi possivel remover o arquivo " + arquivo.getName());
                    }
                }
            }
            return RepeatStatus.FINISHED;
        };
    }

}
