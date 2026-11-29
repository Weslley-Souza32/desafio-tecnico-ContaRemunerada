package br.com.contaremunerada.fechamento.scheduler;

import br.com.contaremunerada.fechamento.service.ExecutarFechamentoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class FechamentoAutomaticoScheduler {

  private static final Logger LOGGER = LoggerFactory.getLogger(FechamentoAutomaticoScheduler.class);
  //private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

  private final Clock clock;
  private final ExecutarFechamentoService executarFechamentoService;

  public FechamentoAutomaticoScheduler(ExecutarFechamentoService executarFechamentoService, Clock clock) {
    this.executarFechamentoService = executarFechamentoService;
    this.clock = clock;
  }

  @Scheduled(cron = "0 5 0 * * *", zone = "America/Sao_Paulo")
  public void executarFechamentoAutomatico() {

    LocalDate dataReferencia = LocalDate.now(clock).minusDays(1);

    try {
      LOGGER.info("Iniciando fechamento automático da data {}",  dataReferencia);

      executarFechamentoService.executar(dataReferencia);

      LOGGER.info("Fechamento automático concluído para {}",  dataReferencia);
    } catch (RuntimeException exception) {
      LOGGER.error(
          "Falha ao executar fechamento automatico da data {}",
          dataReferencia,
          exception
      );
    }
  }
}
