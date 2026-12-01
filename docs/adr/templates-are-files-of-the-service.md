# Templates are files of the service

A Template is a directory of files in the service's image, not a row in Postgres: `index.html` with a sample of
every kind of Slide it offers, the pictures and fonts they use, and `TEMPLATE.md` carrying its title and the rules
the model follows. `templates/common/<key>/` is offered to every Author, `templates/authors/<telegram id>/<key>/`
to that Author alone, so who may draw with what is the layout of the repository and nothing else.

Postgres keeps the key the Task was launched with and no more. The Worker carries no Template of its own: it asks
the service for the one its Task names, unpacks it into the drawing directory and fills the copy.

Files, not rows: a Template is written, reviewed and rolled back like the rest of the code, and adding one needs
no access to the database. The price is that no Template appears or changes without a new service image — worth paying
while every Template is written by hand and by one person.
