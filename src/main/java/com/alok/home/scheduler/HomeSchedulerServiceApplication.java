package com.alok.home.scheduler;

import com.alok.home.commons.audit.client.AuditEventClient;
import com.alok.home.commons.audit.model.AuditEventCategory;
import com.alok.home.commons.audit.model.AuditEventRequest;
import com.alok.home.commons.audit.model.AuditOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class HomeSchedulerServiceApplication {

	private static final Logger log = LoggerFactory.getLogger(HomeSchedulerServiceApplication.class);

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private AuditEventClient auditEventClient;

	public static void main(String[] args) {
		SpringApplication.run(HomeSchedulerServiceApplication.class, args);
	}

	@Scheduled(cron = "${cron.expense}")
	public void scheduleExpenseSheetRefresh() {
		runScheduledRefresh("refresh-expense-sheet", "/home/etl/gsheet/refresh/expense");
	}

	@Scheduled(cron = "${cron.tax}")
	public void scheduleTaxSheetRefresh() {
		runScheduledRefresh("refresh-tax-sheet", "/home/etl/gsheet/refresh/tax");
	}

	@Scheduled(cron = "${cron.investment}")
	public void scheduleInvestmentSheetRefresh() {
		runScheduledRefresh("refresh-investment-sheet", "/home/etl/gsheet/refresh/investment");
	}

	@Scheduled(cron = "${cron.odion}")
	public void scheduleOdionSheetRefresh() {
		runScheduledRefresh("refresh-odion-transactions", "/home/etl/gsheet/refresh/odion/transactions");
	}

	private void runScheduledRefresh(String action, String path) {
		log.info("Cron - {}", action);
		try {
			ResponseEntity<String> response = restTemplate.getForEntity("http://localhost:8081" + path, String.class);
			int statusCode = response.getStatusCode().value();
			auditEventClient.record(new AuditEventRequest(
					"system", AuditEventCategory.SCHEDULED_ACTIVITY, "home-scheduler-task", action,
					"GET", path, AuditOutcome.SUCCESS, statusCode
			));
			log.info("Scheduled activity response code: {}", statusCode);
		} catch (HttpStatusCodeException exception) {
			auditEventClient.record(new AuditEventRequest(
					"system", AuditEventCategory.SCHEDULED_ACTIVITY, "home-scheduler-task", action,
					"GET", path, AuditOutcome.FAILURE, exception.getStatusCode().value()
			));
			throw exception;
		} catch (RuntimeException exception) {
			auditEventClient.record(new AuditEventRequest(
					"system", AuditEventCategory.SCHEDULED_ACTIVITY, "home-scheduler-task", action,
					"GET", path, AuditOutcome.FAILURE, null
			));
			throw exception;
		}
	}

}
