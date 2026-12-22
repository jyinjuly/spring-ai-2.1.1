package com.tengeer.springai.corefeatures.toolcalling.tools;

public class CurrencyExchangeTools {

    public String exchange(CurrentExchangeRequest request) {
        double rate = switch (request.fromCurrency().toUpperCase() + "_" + request.toCurrency().toUpperCase()) {
            case "CNY_USD" -> 0.14;
            case "USD_CNY" -> 7.15;
            case "EUR_CNY" -> 7.80;
            case "CNY_EUR" -> 0.128;
            default -> 1.0;
        };

        double result = request.amount() * rate;
        return String.format("%.2f %s 约等于 %.2f %s（模拟汇率: %.2f）",
                request.amount(), request.fromCurrency(),
                result, request.toCurrency(), rate);
    }

    public record CurrentExchangeRequest(
            String fromCurrency,
            String toCurrency,
            double amount
    ) {}

}
