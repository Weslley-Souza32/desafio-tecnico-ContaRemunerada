package br.com.contaremunerada.fechamento.scheduler;

import br.com.contaremunerada.fechamento.service.ExecutarFechamentoService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;

import java.time.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

class FechamentoAutomaticoSchedulerTest {

  @Test
  void deveExecutarFechamentoDoDiaAnterior() {

    ZoneId zona = ZoneId.of("America/Sao_Paulo");

    Clock relogioFixo = Clock.fixed(
        Instant.parse("2026-11-30T03:05:00Z"),
        zona
    );

    ExecutarFechamentoService service =
        Mockito.mock(ExecutarFechamentoService.class);

    FechamentoAutomaticoScheduler scheduler =
        new FechamentoAutomaticoScheduler(
            service,
            relogioFixo
        );

    scheduler.executarFechamentoAutomatico();

    verify(service, times(1))
        .executar(LocalDate.of(2026, 11, 29));
  }

  @Test
  void deveAgendarFechamentoParaMeiaNoiteECinco() throws Exception {

    var metodo = FechamentoAutomaticoScheduler.class
        .getMethod("executarFechamentoAutomatico");

    Scheduled agendamento = metodo.getAnnotation(Scheduled.class);

    assertNotNull(agendamento);

    assertEquals("0 5 0 * * *", agendamento.cron());
    assertEquals("America/Sao_Paulo", agendamento.zone());

    CronExpression expressao = CronExpression.parse(agendamento.cron());

    ZonedDateTime referencia = ZonedDateTime.of(
        2026, 11, 29, 14, 30, 0, 0,
        ZoneId.of(agendamento.zone())
    );

    ZonedDateTime proximaExecucao = expressao.next(referencia);

    assertNotNull(proximaExecucao);

    assertEquals(ZonedDateTime.of(
            2026, 11, 30, 0, 5, 0, 0,
            ZoneId.of("America/Sao_Paulo")
        ),
        proximaExecucao
    );
  }
}