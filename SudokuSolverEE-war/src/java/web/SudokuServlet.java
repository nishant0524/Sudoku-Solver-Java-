package web;

import ejb.SudokuSolverBean;
import java.io.IOException;
import java.io.PrintWriter;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SudokuServlet")
public class SudokuServlet extends HttpServlet {

    @EJB
    private SudokuSolverBean solverBean;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        int[][] board = new int[9][9];

        // Get input from the form
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                String param = request.getParameter("cell_" + row + "_" + col);
                if (param != null && !param.isEmpty()) {
                    try {
                        board[row][col] = Integer.parseInt(param);
                    } catch (NumberFormatException e) {
                        board[row][col] = 0;
                    }
                } else {
                    board[row][col] = 0;
                }
            }
        }

        boolean solved = solverBean.solveSudoku(board);

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Sudoku Result</title>");
        out.println("<style>");
        out.println("table { border-collapse: collapse; margin: 20px auto; }");
        out.println("td { border: 1px solid black; width: 40px; height: 40px; text-align: center; font-size: 16px; }");
        out.println(".thick-border { border: 2px solid black; }");
        out.println("</style></head><body>");

        out.println("<h2 style='text-align:center;'>Solved Sudoku</h2>");

        if (solved) {
            out.println("<table>");
            for (int row = 0; row < 9; row++) {
                out.println("<tr>");
                for (int col = 0; col < 9; col++) {
                    String thickLeft = (col % 3 == 0) ? "thick-border" : "";
                    String thickTop = (row % 3 == 0) ? "thick-border" : "";
                    out.println("<td class='" + thickLeft + " " + thickTop + "'>" + board[row][col] + "</td>");
                }
                out.println("</tr>");
            }
            out.println("</table>");
        } else {
            out.println("<p style='text-align:center; color:red;'>Sudoku puzzle cannot be solved.</p>");
        }

        out.println("<div style='text-align:center;'><a href='index.html'>Try Another</a></div>");
        out.println("</body></html>");
    }
}
