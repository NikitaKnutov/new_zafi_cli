const assert = require("assert");
const fs = require("fs");
const path = require("path");
const vm = require("vm");

function loadMoneyDecimal() {
    const root = path.resolve(__dirname, "../..");
    const source = fs.readFileSync(
            path.join(root, "main/resources/assets/js/core/money-decimal.js"),
            "utf8");
    const context = {
        window: {},
        console: console
    };
    vm.runInNewContext(source, context, { filename: "money-decimal.js" });
    return context.window.MoneyDecimal;
}

const MoneyDecimal = loadMoneyDecimal();

function test(name, run) {
    try {
        run();
        console.log("ok - " + name);
    } catch (error) {
        error.message = name + ": " + error.message;
        throw error;
    }
}

test("rounds half up like Java BigDecimal", function () {
    assert.strictEqual(
            MoneyDecimal.of("1.005").round(2).toPlainString(2, 2),
            "1.01");
    assert.strictEqual(
            MoneyDecimal.of("-1.005").round(2).toPlainString(2, 2),
            "-1.01");
});

test("calculates fiat to crypto conversion with source commission", function () {
    const result = MoneyDecimal.calculateConversionResult({
        currentSum: "1000.00",
        exchangeRate: "2.00000000",
        currentIsCrypto: false,
        targetIsCrypto: true,
        reverseExchangeRate: false,
        commissionSource: null
    });

    assert.strictEqual(result.resultSum.toPlainString(8, 8), "2000.00000000");
    assert.strictEqual(result.commissionSum.toPlainString(2, 2), "0.00");
    assert.strictEqual(result.commissionSource, "CURRENT");
});

test("calculates crypto to fiat conversion with target commission", function () {
    const result = MoneyDecimal.calculateConversionResult({
        currentSum: "2.00000000",
        exchangeRate: "500.00000000",
        currentIsCrypto: true,
        targetIsCrypto: false,
        reverseExchangeRate: false,
        commissionSource: "CURRENT"
    });

    assert.strictEqual(result.resultSum.toPlainString(2, 2), "1000.00");
    assert.strictEqual(result.commissionSum.toPlainString(2, 2), "0.00");
    assert.strictEqual(result.commissionSource, "TARGET");
});

test("calculates fiat to fiat conversion with source commission", function () {
    const result = MoneyDecimal.calculateConversionResult({
        currentSum: "1000.00",
        exchangeRate: "0.50000000",
        currentIsCrypto: false,
        targetIsCrypto: false,
        reverseExchangeRate: false,
        commissionSource: "CURRENT"
    });

    assert.strictEqual(result.resultSum.toPlainString(2, 2), "500.00");
    assert.strictEqual(result.commissionSum.toPlainString(2, 2), "0.00");
    assert.strictEqual(result.commissionSource, "CURRENT");
});

test("calculates fiat to fiat conversion with target commission", function () {
    const result = MoneyDecimal.calculateConversionResult({
        currentSum: "1000.00",
        exchangeRate: "0.50000000",
        currentIsCrypto: false,
        targetIsCrypto: false,
        reverseExchangeRate: false,
        commissionSource: "TARGET"
    });

    assert.strictEqual(result.resultSum.toPlainString(2, 2), "500.00");
    assert.strictEqual(result.commissionSum.toPlainString(2, 2), "0.00");
    assert.strictEqual(result.commissionSource, "TARGET");
});

test("calculates reverse exchange rate conversion", function () {
    const result = MoneyDecimal.calculateConversionResult({
        currentSum: "1000.00",
        exchangeRate: "4.00000000",
        currentIsCrypto: false,
        targetIsCrypto: true,
        reverseExchangeRate: true,
        commissionSource: null
    });

    assert.strictEqual(result.resultSum.toPlainString(8, 8), "250.00000000");
    assert.strictEqual(result.commissionSum.toPlainString(2, 2), "0.00");
});

test("calculates output commission percent and totals", function () {
    assert.strictEqual(
            MoneyDecimal.calculateCommissionFromPercent("1000.00", "0.1", 2).toPlainString(2, 2),
            "1.00");
    assert.strictEqual(
            MoneyDecimal.calculatePercentFromCommission("1000.00", "1.00").toPlainString(8, 0),
            "0.1");

    const result = MoneyDecimal.calculateOutputTotals({
        baseSum: "1000.00",
        scale: 2,
        rows: [
            { typeTitle: "Приход", sum: "10.00", brokersCommission: true },
            { typeTitle: "Уход", sum: "2.50", brokersCommission: false }
        ]
    });

    assert.strictEqual(result.debitSum.toPlainString(2, 2), "10.00");
    assert.strictEqual(result.creditSum.toPlainString(2, 2), "2.50");
    assert.strictEqual(result.brokerageCommission.toPlainString(2, 2), "10.00");
    assert.strictEqual(result.otherCommission.toPlainString(2, 2), "2.50");
    assert.strictEqual(result.totalSum.toPlainString(2, 2), "1007.50");
    assert.strictEqual(result.totalCommission.toPlainString(2, 2), "12.50");
});

test("calculates crypto output totals at crypto scale", function () {
    assert.strictEqual(
            MoneyDecimal.calculateCommissionFromPercent("2.00000000", "0.1", 8).toPlainString(8, 8),
            "0.00200000");

    const result = MoneyDecimal.calculateOutputTotals({
        baseSum: "2.00000000",
        scale: 8,
        rows: [
            { typeTitle: "Приход", sum: "0.00200000", brokersCommission: true },
            { typeTitle: "Уход", sum: "0.00050000", brokersCommission: false }
        ]
    });

    assert.strictEqual(result.totalSum.toPlainString(8, 8), "2.00150000");
    assert.strictEqual(result.totalCommission.toPlainString(8, 8), "0.00250000");
});

console.log("money-decimal tests passed");
