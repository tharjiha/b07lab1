import java.util.*;
import java.io.*;

public class Polynomial {
	double[] coefficients;
	int[] powers;

	public Polynomial(double[] c, int[] p) {
		coefficients = c;
		powers = p;
	}

	public Polynomial() {
		double[] array1 = { 0 };
		int[] array2 = { 0 };
		coefficients = array1;
		powers = array2;
	}

	public Polynomial(File myfile) throws IOException {
		ArrayList<Integer> powerA = new ArrayList<>();
		ArrayList<Double> coefficientA = new ArrayList<>();

		Scanner in = new Scanner(myfile);
		String polynomial = in.nextLine();
		in.close();

		String[] polynomialSplit = polynomial.split("(?=[+-])");

		for (String poly : polynomialSplit) {
			if (poly.contains("x")) {
				String[] termSplit = poly.split("x");

				if (termSplit[0].equals("") || termSplit[0].equals("+")) {
					coefficientA.add(1.0);
				} else if (termSplit[0].equals("-")) {
					coefficientA.add(-1.0);
				} else {
					coefficientA.add(Double.parseDouble(termSplit[0]));
				}

				if (termSplit.length > 1 && !termSplit[1].equals("")) {
					powerA.add(Integer.parseInt(termSplit[1]));
				} else {
					powerA.add(1);
				}
			} else {
				powerA.add(0);
				coefficientA.add(Double.parseDouble(poly));
			}
		}

		Polynomial p = convert(powerA, coefficientA);
		coefficients = p.coefficients;
		powers = p.powers;
	}

	public Polynomial add(Polynomial x) {
		ArrayList<Integer> powerA = new ArrayList<>();
		ArrayList<Double> coefficientA = new ArrayList<>();

		for (int j = 0; j < x.coefficients.length; j++) {
			coefficientA.add(x.coefficients[j]);
			powerA.add(x.powers[j]);
		}
		for (int i = 0; i < coefficients.length; i++) {
			if (powerA.indexOf(powers[i]) != -1) {
				int j = powerA.indexOf(powers[i]);
				coefficientA.set(j, coefficients[i] + coefficientA.get(j));
			} else {
				coefficientA.add(coefficients[i]);
				powerA.add(powers[i]);
			}
		}
		for (int i = 0; i < coefficientA.size(); i++) { // remove all zeros
			if (coefficientA.get(i) == 0) {
				coefficientA.remove(i);
				powerA.remove(i);
			}
		}

		return convert(powerA, coefficientA);
	}

	private double pow(double x, int i) {
		double result = 1;
		for (int j = 0; j < i; j++) {
			result *= x;
		}
		return result;
	}

	private Polynomial convert(ArrayList<Integer> powerA, ArrayList<Double> coefficientA) {
		int[] powerF = new int[powerA.size()];
		double[] coefficientF = new double[coefficientA.size()];
		for (int i = 0; i < coefficientA.size(); i++) {
			powerF[i] = powerA.get(i);
			coefficientF[i] = coefficientA.get(i);
		}

		Polynomial sum = new Polynomial(coefficientF, powerF);
		return sum;
	}

	public double evaluate(double x) {
		double value = 0;
		for (int i = 0; i < coefficients.length; i++) {
			value += coefficients[i] * pow(x, powers[i]);
		}
		return value;
	}

	public boolean hasRoot(double x) {
		return evaluate(x) == 0; // tolerance approach
	}

	public Polynomial multiply(Polynomial p2) {
		ArrayList<Integer> powerA = new ArrayList<>();
		ArrayList<Double> coefficientA = new ArrayList<>();

		for (int i = 0; i < p2.coefficients.length; i++) { // multiply
			for (int j = 0; j < coefficients.length; j++) {
				powerA.add(powers[j] + p2.powers[i]);
				coefficientA.add(coefficients[j] * p2.coefficients[i]);
			}
		}

		for (int i = 0; i < powerA.size(); i++) {
			for (int j = i + 1; j < powerA.size(); j++) {
				if (powerA.get(i) == powerA.get(j)) {
					coefficientA.set(i, coefficientA.get(i) + coefficientA.get(j));
					powerA.remove(j);
					coefficientA.remove(j);
					j--;
				}
			}
		}

		for (int i = 0; i < coefficientA.size(); i++) { // remove all zeros
			if (coefficientA.get(i) == 0) {
				coefficientA.remove(i);
				powerA.remove(i);
			}
		}

		if (powerA.size() == 0) {
			powerA.add(0);
			coefficientA.add(0.0);
		}

		return convert(powerA, coefficientA);
	}

	void saveToFile(String fileName) throws IOException { // file name end in .txt
		String polynomial = "";
		if (coefficients.length == 1 && coefficients[0] == 0) {
			polynomial = "0";
		} else {
			for (int i = 0; i < coefficients.length; i++) {
				double c = coefficients[i];
				int p = powers[i];

				if (c == 0) {
					continue;
				}

				if ((!(polynomial.equals(""))) && c > 0) {
					polynomial = polynomial + "+";
				}

				if (p == 0) {
					if (c == (int) c) {
						polynomial = polynomial + String.valueOf(((int) c));
					} else {
						polynomial = polynomial + String.valueOf((c));
					}
				} else {
					if (c == 1.0) {

					} else if (c == -1.0) {
						polynomial = polynomial + "-";
					} else {
						if (c == (int) c) {
							polynomial = polynomial + String.valueOf(((int) c));
						} else {
							polynomial = polynomial + String.valueOf((c));
						}
					}

					polynomial = polynomial + "x";
					if (p != 1) {
						polynomial = polynomial + String.valueOf((p));
					}
				}
			}
		}

		File file = new File(fileName);
		FileWriter output = new FileWriter(file, false);

		output.write(polynomial);
		output.close();
	}
}