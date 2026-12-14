package br.com.sankhya.bhz.central.eventos;

import br.com.sankhya.extensions.eventoprogramavel.EventoProgramavelJava;
import br.com.sankhya.jape.event.PersistenceEvent;
import br.com.sankhya.jape.event.TransactionContext;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.jape.wrapper.JapeWrapper;

import java.math.BigDecimal;
import java.util.Collection;

public class AtualizaConferenteAPP implements EventoProgramavelJava {

    private final JapeWrapper CabecalhoConferenciaDAO = JapeFactory.dao("CabecalhoConferencia");
    private final JapeWrapper ConferenteDAO = JapeFactory.dao("AD_CADCONF");

    @Override
    public void beforeInsert(PersistenceEvent event) throws Exception {

    }

    @Override
    public void beforeUpdate(PersistenceEvent event) throws Exception {

    }

    @Override
    public void beforeDelete(PersistenceEvent event) throws Exception {

    }

    @Override
    public void afterInsert(PersistenceEvent event) throws Exception {
        DynamicVO conferenteVO = (DynamicVO) event.getVo();
        BigDecimal nuconf = conferenteVO.asBigDecimal("NUCONF");
        BigDecimal codusu = conferenteVO.asBigDecimal("CODUSU");

        if (nuconf == null || codusu == null) {
            return;
        }

        BigDecimal codConf = buscarCodigoConferente(codusu);
        DynamicVO conferenciaVO = CabecalhoConferenciaDAO.findByPK(nuconf);

        if (conferenciaVO != null) {
            CabecalhoConferenciaDAO.prepareToUpdate(conferenciaVO)
                    .set("AD_CODCONF", codConf)
                    .update();
        }
    }

    private BigDecimal buscarCodigoConferente(BigDecimal codusu) throws Exception {
        BigDecimal codConf = null;
        Collection<DynamicVO> conferentes = ConferenteDAO.find("TIPO = ? AND CODUSU = ?", "C", codusu);

        for (DynamicVO conferenteVO : conferentes) {
            BigDecimal codConfAtual = conferenteVO.asBigDecimal("CODCONF");

            if (codConfAtual != null && (codConf == null || codConfAtual.compareTo(codConf) < 0)) {
                codConf = codConfAtual;
            }
        }

        return codConf == null ? BigDecimal.ZERO : codConf;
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
}
