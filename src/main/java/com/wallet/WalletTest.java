package com.wallet;

import java.math.BigDecimal;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class WalletTest {
    public static void main(String[] args) {
        // //Create user
        // users user = new users(0, "raju", "raju@example.com");
        // UserDAO dao = new UserDAO();
        // dao.createUser(user);

        // //get user id by name
        // long id=dao.getUserIdByName(user.getName());

        // //create wallet for the user we just created
        // Wallets w1=new Wallets(id);
        // WalletDAO w=new WalletDAO();
        // w.createWallet(id);
        // w.getWallets();

        // WalletDAO walletDAO = new WalletDAO();

        // Wallets wallet = walletDAO.getWalletByUserId(1);

        // if (wallet != null) {
        //     System.out.println("Wallet ID: " + wallet.getId());
        //     System.out.println("User ID: " + wallet.getUserId());
        //     System.out.println("Balance: " + wallet.getBalance());
        //     System.out.println("Currency: " + wallet.getCurrency());
        //     System.out.println("Status: " + wallet.getStatus());
        //     System.out.println("Version: " + wallet.getVersion());
        // } else {
        //     System.out.println("Wallet not found!");
        // }

        // WalletDAO walletDAO = new WalletDAO();

        // // Add ₹500 to user ID 1
        // walletDAO.addBalance(1, new BigDecimal("500"));

        // // Fetch updated wallet
        // Wallets wallet = walletDAO.getWalletByUserId(1);

        // if (wallet != null) {
        //     System.out.println("Updated Balance: " + wallet.getBalance());
        // }

        WalletDAO walletDAO = new WalletDAO();

        // walletDAO.deductBalance(1, new BigDecimal("500"));

        // Wallets wallet = walletDAO.getWalletByUserId(1);

        // if (wallet != null) {
        //     System.out.println("Remaining Balance: " + wallet.getBalance());
        // }

       TransferDAO dao = new TransferDAO();

        //tr.transferMoney(1, 2, new BigDecimal("1000"));
        //tr.transferMoney(1, 2, new BigDecimal("10000"));
        //tr.transferMoney(1, 33, new BigDecimal("1000"));
       // tr.transferMoney(33, 2, new BigDecimal("1000"));
       //tr.transferMoney(5, 2, new BigDecimal("1000"));
       //tr.transferMoney(1, 5, new BigDecimal("1000"));
       //tr.transferMoney(1, 2, new BigDecimal("-1000"));
      // tr.transferMoney(1, 2, new BigDecimal("0"));
      //tr.transferMoney(1, 1, new BigDecimal("1000"));

    //   try {

    //        //dao.transferMoney(5, 2, new BigDecimal("1000"));
    //        //dao.transferMoney(1, 2, new BigDecimal("-100"));
    //        //dao.transferMoney(1, 2, new BigDecimal("0"));
    //     //dao.transferMoney(1, 1, new BigDecimal("1000"));
    //     // dao.transferMoney(1, 2, null);
    //     // } catch (WalletNotFoundException e) {
    //     //     System.out.println(e.getMessage());

    //     // } catch (WalletInactiveException e) {
    //     //     System.out.println(e.getMessage());

    //     // } catch (InsufficientFundsException e) {
    //     //     System.out.println(e.getMessage());

    //     // } catch (IllegalArgumentException e) {
    //     //     System.out.println(e.getMessage());

    //     // } catch (TransferFailedException e) {
    //     //     e.printStackTrace();
    //     // }
    //     // finally {
    //     //     AbandonedConnectionCleanupThread.checkedShutdown();
    //     // }
    // }
    //dao.transferMoney(1, 2, new BigDecimal("1000"));
    //dao.transferMoney(1, 2, new BigDecimal("100000"));
    //ao.transferMoney(1, 2, new BigDecimal("1000"));
    //dao.transferMoney(1, 2, new BigDecimal("100000"));
    //dao.transferMoney(1, 999, new BigDecimal("1000"));
    //dao.transferMoney(1, 2, new BigDecimal("1000"));
    }
}
