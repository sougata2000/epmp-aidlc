package com.msil.epmp.epmp_ai.adapter;

import com.msil.epmp.epmp_ai.model.ProjectPlanning.RiskRegister;
import com.msil.epmp.epmp_ai.model.ProjectPlanning.Wbs;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PlanningDraftStore {

    private final JdbcClient jdbc;
    private final ObjectMapper mapper;

    public PlanningDraftStore(JdbcClient jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public void save(Wbs wbs) {
        save(wbs.id(), "WBS", null, wbs);
    }

    public void save(RiskRegister risks) {
        save(risks.id(), "RISKS", risks.wbsId(), risks);
    }

    public Optional<Wbs> findWbs(UUID id) {
        return find(id, "WBS", Wbs.class);
    }

    public Optional<RiskRegister> findRisks(UUID id) {
        return find(id, "RISKS", RiskRegister.class);
    }

    private void save(UUID id, String kind, UUID wbsId, Object draft) {
        jdbc.sql("""
                INSERT INTO planning_draft (id, kind, wbs_id, draft)
                VALUES (:id, :kind, CAST(:wbsId AS uuid), CAST(:draft AS jsonb))
                """)
                .param("id", id)
                .param("kind", kind)
                .param("wbsId", wbsId)
                .param("draft", mapper.writeValueAsString(draft))
                .update();
    }

    private <T> Optional<T> find(UUID id, String kind, Class<T> type) {
        return jdbc.sql("SELECT draft FROM planning_draft WHERE id = :id AND kind = :kind")
                .param("id", id)
                .param("kind", kind)
                .query((result, row) -> mapper.readValue(result.getString("draft"), type))
                .optional();
    }
}
