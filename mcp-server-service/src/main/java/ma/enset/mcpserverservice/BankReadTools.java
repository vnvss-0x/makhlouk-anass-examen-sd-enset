package ma.enset.mcpserverservice;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * MCP tools exposed to the chatbot. They only call the query (read) side of the business services,
 * so the assistant can consult data but never change it.
 */
@Component
public class BankReadTools {
    private final RestClient beneficiaries;
    private final RestClient transfers;

    public BankReadTools(@LoadBalanced RestClient.Builder loadBalancedRestClientBuilder) {
        this.beneficiaries = loadBalancedRestClientBuilder.clone().baseUrl("http://beneficiary-service/queries/beneficiaries").build();
        this.transfers = loadBalancedRestClientBuilder.clone().baseUrl("http://transfer-service/queries/transfers").build();
    }

    @Tool(description = "Liste les bénéficiaires (id, nom, prénom, RIB, type PHYSIQUE ou MORALE). Le mot-clé filtre sur le nom ou le prénom.")
    public String listBeneficiaries(@ToolParam(description = "Mot-clé sur le nom ou prénom, vide pour tous", required = false) String keyword) {
        return beneficiaries.get().uri(u -> u.queryParamIfPresent("keyword", java.util.Optional.ofNullable(keyword).filter(k -> !k.isBlank())).build())
                .retrieve().body(String.class);
    }

    @Tool(description = "Détail d'un bénéficiaire à partir de son identifiant (UUID)")
    public String getBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
        return beneficiaries.get().uri("/{id}", id).retrieve().body(String.class);
    }

    @Tool(description = "Liste les virements (id, beneficiaryId, RIB débité, montant en DH, description, date, type NORMAL/INSTANTANE, état). "
            + "Filtre optionnel par bénéficiaire ou par état PENDING, EXECUTED, REJECTED, CANCELED.")
    public String listTransfers(@ToolParam(description = "Identifiant du bénéficiaire", required = false) String beneficiaryId,
                                @ToolParam(description = "PENDING, EXECUTED, REJECTED ou CANCELED", required = false) String status) {
        return transfers.get().uri(u -> u
                        .queryParamIfPresent("beneficiaryId", java.util.Optional.ofNullable(beneficiaryId).filter(s -> !s.isBlank()))
                        .queryParamIfPresent("status", java.util.Optional.ofNullable(status).filter(s -> !s.isBlank()))
                        .build())
                .retrieve().body(String.class);
    }

    @Tool(description = "Détail d'un virement à partir de son identifiant (UUID)")
    public String getTransfer(@ToolParam(description = "Identifiant du virement") String id) {
        return transfers.get().uri("/{id}", id).retrieve().body(String.class);
    }
}
