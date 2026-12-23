package app.service;

import org.springframework.stereotype.Service;

@Service
public class AreaChecker {
    public boolean contains(double x, double y, double r) {
        double halfR = r / 2.0;
        boolean inSemicircle = y >= 0 && x * x + y * y <= halfR * halfR;
        boolean inRectangle = x >= 0 && x <= halfR && y >= -r && y <= 0;
        return inSemicircle || inRectangle;
    }
}
