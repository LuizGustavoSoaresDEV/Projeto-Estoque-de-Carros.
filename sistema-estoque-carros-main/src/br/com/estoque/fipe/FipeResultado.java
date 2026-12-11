package br.com.estoque.fipe;

/**
 * Representa o resultado de uma consulta à API FIPE.
 * Os campos mapeiam o JSON retornado pelo endpoint:
 *   GET /cars/brands/{brandId}/models/{modelId}/years/{yearId}
 *
 * Exemplo de resposta da API:
 * {
 *   "brand": "VW - VolksWagen",
 *   "model": "AMAROK High.CD ...",
 *   "modelYear": 2014,
 *   "fuel": "Diesel",
 *   "codeFipe": "005340-6",
 *   "price": "R$ 148.590,00",
 *   "referenceMonth": "abril de 2026"
 * }
 */
public class FipeResultado {

    private String brand;           // marca
    private String model;           // modelo
    private int    modelYear;       // ano do modelo
    private String fuel;            // combustível
    private String codeFipe;        // código FIPE
    private String price;           // preço (ex: "R$ 148.590,00")
    private String referenceMonth;  // mês de referência da tabela

    // ── Getters ─────────────────────────────────────────────────────
    public String getBrand()          { return brand; }
    public String getModel()          { return model; }
    public int    getModelYear()      { return modelYear; }
    public String getFuel()           { return fuel; }
    public String getCodeFipe()       { return codeFipe; }
    public String getPrice()          { return price; }
    public String getReferenceMonth() { return referenceMonth; }

    // ── Setters (necessários para o parser JSON manual) ─────────────
    public void setBrand(String brand)                   { this.brand          = brand; }
    public void setModel(String model)                   { this.model          = model; }
    public void setModelYear(int modelYear)              { this.modelYear      = modelYear; }
    public void setFuel(String fuel)                     { this.fuel           = fuel; }
    public void setCodeFipe(String codeFipe)             { this.codeFipe       = codeFipe; }
    public void setPrice(String price)                   { this.price          = price; }
    public void setReferenceMonth(String referenceMonth) { this.referenceMonth = referenceMonth; }

    /** Converte o preço string da FIPE ("R$ 148.590,00") para double */
    public double getPrecoNumerico() {
        try {
            // Remove "R$ ", pontos de milhar e troca vírgula por ponto
            String limpo = price
                    .replace("R$", "")
                    .replace(".", "")
                    .replace(",", ".")
                    .trim();
            return Double.parseDouble(limpo);
        } catch (Exception e) {
            return 0.0;
        }
    }

    @Override
    public String toString() {
        return String.format(
            "Marca: %s | Modelo: %s | Ano: %d | Combustível: %s%n" +
            "Código FIPE: %s | Preço FIPE: %s | Referência: %s",
            brand, model, modelYear, fuel,
            codeFipe, price, referenceMonth
        );
    }
}
