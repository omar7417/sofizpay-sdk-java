package com.sofizpay.sdk;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class ExhaustiveSDKTest {

    public static void main(String[] args) {
        // Test Credentials
        String pub = "GB3R3DRQXBPSC2XSFLPDRVCAVRCVJXAPJGBPMJ45JBRJC5QJPM7QTUSO";
        String encSk = "SCILSE4IMSKSZ7PPDP26CXOYFXWLUER47X5ROMYE6XLWSCZX2UPFKBCO";
        String txHash = "0000000000000000000000000000000000000000000000000000000000000000";

        SofizPayStellarSDK sdk = new SofizPayStellarSDK(false); // Mainnet
        System.out.println("--- Starting SofizPay Java SDK Test (v" + sdk.getVersion() + ") ---");

        try {
            // 1. Core: Fetch Balance
            SofizPayStellarSDK.BalanceResult balance = sdk.getBalance(pub);
            System.out.println("1. Get Balance: " + balance.balance + " (Success: " + balance.success + ")");

            // 2. Core: Transaction History
            SofizPayStellarSDK.TransactionHistoryResult history = sdk.getTransactions(pub, 5);
            System.out.println("2. Get Transactions: " + history.transactions.size() + " items");

            // 3. Core: Public Key Discovery
            SofizPayStellarSDK.PublicKeyResult pkResult = sdk.getPublicKey(pub);
            System.out.println("3. Get Public Key (Validation): " + (pkResult.success ? "Success" : "Expected fail"));

            // 4. Core: Search by Memo
            SofizPayStellarSDK.SearchTransactionsResult search = sdk.searchTransactionsByMemo(pub, "test", 2);
            System.out.println("4. Search by Memo: Found " + search.transactions.size() + " matches");

            // 5. Core: Transaction by Hash
            SofizPayStellarSDK.TransactionByHashResult txResult = sdk.getTransactionByHash(txHash);
            System.out.println("5. Get Transaction by Hash: Found=" + txResult.found);

            // 6. CIB: Create Transaction
            SofizPayStellarSDK.CIBTransactionData cibData = new SofizPayStellarSDK.CIBTransactionData();
            cibData.account = pub;
            cibData.amount = "100.0";
            cibData.full_name = "Java SDK Tester";
            cibData.phone = "0661000000";
            cibData.email = "test@sofizpay.com";
            cibData.memo = "Test CIB Pay";
            cibData.redirect = false;

            SofizPayStellarSDK.CIBTransactionResult cibCreate = sdk.makeCIBTransaction(cibData);
            System.out.println("6. CIB Create: Success=" + cibCreate.success);

            // 7. CIB: Check Status
            if (cibCreate.success && cibCreate.data != null) {
                String orderNo = "1234567890"; // Mock
                SofizPayStellarSDK.ServiceResult status = sdk.checkCIBStatus(orderNo);
                System.out.println("7. CIB Status: Success=" + status.success);
            } else {
                System.out.println("7. CIB Status: Skipped");
            }

            // 8. Services: Get Products
            SofizPayStellarSDK.ServiceResult products = sdk.getProducts(encSk);
            System.out.println("8. Get Products: Success=" + products.success);

            // 9. Services: Operation History
            SofizPayStellarSDK.ServiceResult opHistory = sdk.getOperationHistory(encSk, 10, 0);
            System.out.println("9. Operation History: Success=" + opHistory.success);

            // 10. Services: Operation Details
            SofizPayStellarSDK.ServiceResult details = sdk.getOperationDetails("OP_12345", encSk);
            System.out.println("10. Operation Details: Success=" + details.success);

            // 11. Mission: Phone Recharge
            Map<String, Object> rechargeData = new HashMap<>();
            rechargeData.put("encrypted_sk", encSk);
            rechargeData.put("phone", "0661000000");
            rechargeData.put("operator", "mobilis");
            rechargeData.put("amount", 100);
            rechargeData.put("offer", "pix");
            
            SofizPayStellarSDK.ServiceResult recharge = sdk.rechargePhone(rechargeData);
            System.out.println("11. Recharge Phone: Success=" + recharge.success);

            // 12. Mission: Internet Recharge
            Map<String, Object> internetData = new HashMap<>();
            internetData.put("encrypted_sk", encSk);
            internetData.put("phone", "0661000000");
            internetData.put("operator", "idoom");
            internetData.put("amount", 2000);
            internetData.put("offer", "adsl");

            SofizPayStellarSDK.ServiceResult internet = sdk.rechargeInternet(internetData);
            System.out.println("12. Recharge Internet: Success=" + internet.success);

            // 13. Mission: Game Recharge
            Map<String, Object> gameData = new HashMap<>();
            gameData.put("encrypted_sk", encSk);
            gameData.put("operator", "freefire");
            gameData.put("playerId", "123456789");
            gameData.put("amount", 100);
            gameData.put("offer", "diamonds");

            SofizPayStellarSDK.ServiceResult game = sdk.rechargeGame(gameData);
            System.out.println("13. Recharge Game: Success=" + game.success);

            // 14. Mission: Pay Bill
            Map<String, Object> billData = new HashMap<>();
            billData.put("encrypted_sk", encSk);
            billData.put("operator", "sonelgaz");
            billData.put("bill_id", "BILL_999");
            billData.put("amount", 5500);

            SofizPayStellarSDK.ServiceResult bill = sdk.payBill(billData);
            System.out.println("14. Pay Bill: Success=" + bill.success);

            // 15. Utility: Signature Verification
            boolean isValid = sdk.verifySignature("test_message", "jHrONYl2NuBhjAYTgRq3xwRuW2ZYZIQlx1VWgiObu5FrSnY78pQ");
            System.out.println("15. Signature Verification: " + isValid);

            // 16. Stream Monitoring
            System.out.println("16. Stream - Starting...");
            SofizPayStellarSDK.StreamResult stream = sdk.startTransactionStream(pub, new SofizPayStellarSDK.TransactionCallback() {
                @Override
                public void onNewTransaction(SofizPayStellarSDK.TransactionInfo tx) {
                    System.out.println("STREAM EVENT: " + tx.hash);
                }
            });
            System.out.println("Stream started: " + stream.success);
            sdk.stopTransactionStream(pub);

        } catch (Exception e) {
            System.err.println("Critical Test Failure: " + e.getMessage());
            e.printStackTrace();
        } finally {
            sdk.close();
        }

        System.out.println("--- SDK Test Completed ---");
    }
}
