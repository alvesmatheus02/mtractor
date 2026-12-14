package br.com.sankhya.bhz.eventos;

import br.com.sankhya.bhz.utils.ErroUtils;
import br.com.sankhya.extensions.eventoprogramavel.EventoProgramavelJava;
import br.com.sankhya.jape.event.PersistenceEvent;
import br.com.sankhya.jape.event.TransactionContext;
import br.com.sankhya.jape.vo.DynamicVO;
import br.com.sankhya.jape.wrapper.JapeFactory;
import br.com.sankhya.modelcore.auth.AuthenticationInfo;

import java.math.BigDecimal;

public class EventoBloqueiaAlteracaoVendedorParceiro implements EventoProgramavelJava {

    @Override
    public void beforeInsert(PersistenceEvent event) throws Exception {
    }

    @Override
    public void beforeUpdate(PersistenceEvent event) throws Exception {
        if (!event.getModifingFields().isModifing("CODVEND")) {
            return;
        }

        DynamicVO parceiroAnteriorVO = (DynamicVO) event.getOldVO();
        DynamicVO parceiroVO = (DynamicVO) event.getVo();

        if (parceiroAnteriorVO == null || parceiroVO == null) {
            return;
        }

        BigDecimal vendedorAnterior = parceiroAnteriorVO.asBigDecimalOrZero("CODVEND");
        BigDecimal vendedorNovo = parceiroVO.asBigDecimalOrZero("CODVEND");

        if (vendedorAnterior.signum() <= 0 || vendedorAnterior.compareTo(vendedorNovo) == 0) {
            return;
        }

        if (usuarioPodeAlterarVendedor()) {
            return;
        }

        ErroUtils.disparaErro(
                "O vendedor preferencial deste parceiro já está preenchido e não pode ser alterado. "
                        + "A alteração é permitida somente para usuários autorizados."
        );
    }

    private boolean usuarioPodeAlterarVendedor() throws Exception {
        AuthenticationInfo autenticacao = AuthenticationInfo.getCurrent();
        if (autenticacao == null || autenticacao.getUserID() == null) {
            return false;
        }

        DynamicVO usuarioVO = JapeFactory.dao("Usuario").findByPK(autenticacao.getUserID());
        return usuarioVO != null && "S".equals(usuarioVO.asString("AD_ALTERVEND"));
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
}
