console.log("welcome");

const search = () => {
    let query = $("#search-input").val();

    if (query === "") {
        $(".search-result").hide();
    } else {
        let url = `http://localhost:8080/search/${query}`;

        fetch(url)
            .then((response) => response.json())
            .then((data) => {
                console.log(data);

                if (data.length === 0) {
                    $(".search-result").html("<div class='list-group-item'>No results found</div>").show();
                    return;
                }

                let text = `<div class='list-group'>`;
                data.forEach((contact) => {
                    text += `<a href='/user/${contact.c_id}/contact' class='list-group-item list-group-item-action'>${contact.name}</a>`;
                });
                text += `</div>`;

                $(".search-result").html(text).show();
            })
            .catch((error) => {
                console.error("Error fetching search data:", error);
                $(".search-result").hide();
            });
    }
};
