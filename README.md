# IndexCounter add-on to makeindex

Adds an counter in brackets to makeindex index entries if several entries of the same word are on the same page.

IndexCounter is a small add-on written in programming language Java to the index processor makeindex. I have written it to solve only one purpose while making a collection of my games of chess with LaTeX, originally only for my private use, but maybe it will also be useful for somebody else with the same problem.

Problem: Sometimes there are several entries for the same item on the same page in an index (in my case chess games indexed by ECO codes), but this fact cannot be seen in the index, as the page number only appears once. Therefore in such a case I wanted to add in round brackets the number of such entries. For example 3 entries of the same item on page 6 should be shown as 6(3).


Solution:

After the initial LaTeX run, there should be an .idx file. then makeindex run creates the .ind file. Note that makeindex needs for now to be run with option -r to disable implicit page range formation to get IndexCounter to work properly.
Then IndexCounter reads in both .idx and .ind file, checks if there are cases with more than one entry of an item at the same page, and if so, modifies in place the .ind file.
Afterwards Latex needs to be called again as usual.

Modification in place is in general not a good idea, but it seems to me the best way to include it into the TeX workflow.


Installing the program:

Compile the Java source (requires Java 8 or newer) and name the jar file IndexCounter.jar.
A build script for ant is provided, then just 'ant' creates the jar file.

Then the program can be run with
    java -jar IndexCounter.jar arguments...
Usually a IndexCounter.jar would have to be used with pathname to the file.

For convenience I also have provided the scripts
   indexcounter      for Linux / Unix
   indexcounter.bat  for Microsoft Windows
They simply call the actual program IndexCounter.jar.


Sample call sequence for file basename.tex:

pdflatex basename.tex
makeindex -r basename
indexcounter basename
pdflatex basename.tex

 (-r in the makeindex call to avoid setting implicit page ranges, as my tool cannot (yet?) handle these.)



Command line options:
  -m [number]           sets maximum length of page numbers part in a line,
                        default 45. Only affects overwritten .ind file.
                        As LaTeX automatically formats the index entries,
                        this parameter does not determine the length in the
                        output file.
                        Therefore this option can usually be ignored.

  -s   or  --silent     silent, no messages shown
  -v   or  --verbose    shows additionally output (for debugging only)


Issues:

- Not working with implicit page ranges (not really easy to solve, as there are also Roman numbers as page numbers possible).
  Therefore makeindex should be called with -r parameter.

- Overwrites .ind file for simplify of integration into LaTeX workflow.
- Do not run indexcounter accidentally twice.

- arara rule only working on Linux, not on Windows.



Author: Martin Titz

This small piece of software is free, as long as I am still named as original author.
