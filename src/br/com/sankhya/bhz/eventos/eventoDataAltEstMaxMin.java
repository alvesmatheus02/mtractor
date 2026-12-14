package br.com.sankhya.bhz.eventos;

import br.com.sankhya.extensions.eventoprogramavel.EventoProgramavelJava;
import br.com.sankhya.jape.event.PersistenceEvent;
import br.com.sankhya.jape.event.TransactionContext;
import br.com.sankhya.jape.vo.DynamicVO;
import com.sankhya.util.TimeUtils;

import java.math.BigDecimal;

public class eventoDataAltEstMaxMin implements EventoProgramavelJava {

    @Override
    public void beforeInsert(PersistenceEvent event) throws Exception {
        DynamicVO estVO = (DynamicVO) event.getVo();

        if (informado(estVO.asBigDecimal("ESTMAX")) || informado(estVO.asBigDecimal("ESTMIN"))) {
            estVO.setProperty("AD_DTALTMAXMIN", TimeUtils.getNow());
        }
    }

    @Override
    public void beforeUpdate(PersistenceEvent event) throws Exception {
        DynamicVO estVO = (DynamicVO) event.getVo();
        DynamicVO estAnteriorVO = (DynamicVO) event.getOldVO();

        boolean alterouMax = !iguais(estVO.asBigDecimal("ESTMAX"), estAnteriorVO.asBigDecimal("ESTMAX"));
        boolean alterouMin = !iguais(estVO.asBigDecimal("ESTMIN"), estAnteriorVO.asBigDecimal("ESTMIN"));

        if (alterouMax || alterouMin) {
            estVO.setProperty("AD_DTALTMAXMIN", TimeUtils.getNow());
        }
    }

    @Override
    public void beforeDelete(PersistenceEvent event) throws Exception {

    }

    @Override
    public void afterInsert(PersistenceEvent event) throws Exception {

    }

    @Override
    public void afterUpdate(PersistenceEvent event) throws Exception {

    }

    @Override
    public void afterDelete(PersistenceEvent event) throws Exception {

    }

    @Override
    public void beforeCommit(TransactionContext tranCtx) throws Exception {

    }

    private boolean informado(BigDecimal valor) {
        return valor != null && valor.signum() != 0;
    }

    private boolean iguais(BigDecimal a, BigDecimal b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.compareTo(b) == 0;
    }
}
