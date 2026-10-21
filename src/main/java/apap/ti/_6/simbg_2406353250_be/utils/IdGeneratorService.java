package apap.ti._6.simbg_2406353250_be.utils;

import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class IdGeneratorService {

    private final Random random = new Random();

    public String generateBahanBakuId() {
        return "BHN" + generateRandom4Digits();
    }

    public String generateResepId() {
        return "RSP" + generateRandom4Digits();
    }

    public String generateResepBahanId() {
        return "RSB" + generateRandom4Digits();
    }

    public String generateMenuSiklusId() {
        return "MNS" + generateRandom4Digits();
    }

    private String generateRandom4Digits() {
        int number = 1000 + random.nextInt(9000);
        return String.valueOf(number);
    }
}