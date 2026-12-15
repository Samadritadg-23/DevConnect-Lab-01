"""Run against a fresh local database with the default skills."""
import json
import sys
from urllib.request import Request, urlopen
from urllib.error import HTTPError

base = "http://127.0.0.1:8080/api/v1/"
dev = "developers"
proj = "projects"


def call(method, path, body=None, status=200):
    data = json.dumps(body).encode() if body is not None else None
    request = Request(base + path, data, {"Content-Type": "application/json"}, method=method)
    try:
        response = urlopen(request, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        raw = response.read()
        print(method, path, response.status)
        assert response.status == status, raw
        if status < 400:
            return json.loads(raw)


def check_saved():
    profile = call("GET", "developers/1")
    project = call("GET", "projects/1")
    assert profile["bio"] == "Learning Spring" and profile["skills"] == ["Java", "SQL"]
    assert profile["activeProjectCount"] == 1
    assert project["description"] == "Track expenses" and project["ownerId"] == 1
    assert project["techStack"] == ["Java", "Spring Boot"]
    assert call("GET", "projects/developers/1") == [project]


def check_api():
    assert call("GET", dev) == [] and call("GET", proj) == []
    person = dict(name="Maya", email="maya@example.org", phoneNumber="+919000000001",
                  bio="Student", yearsOfExperience=1, skillIds=[2])
    d = call("POST", dev, person, 201)
    assert d["id"] == 1 and d["skills"] == ["Python"]
    assert set(d) == {"id", "name", "email", "bio", "yearsOfExperience", "githubUrl",
                      "linkedInUrl", "skills", "activeProjectCount", "createdAt", "updatedAt"}
    assert call("GET", "developers/1") == d
    assert call("GET", dev) == [d]
    call("POST", dev, dict(person, email="other@example.org"), 409)
    call("POST", dev, dict(person, phoneNumber="+919000000002"), 409)
    call("PUT", "developers/1", {"name": "Incomplete"}, 400)
    person.update(name="Maya Das", skillIds=[1, 5, 1])
    full = call("PUT", "developers/1", person)
    assert full["createdAt"] == d["createdAt"] and full["skills"] == ["Java", "SQL"]
    changed = call("PATCH", "developers/1", {"bio": "Learning Spring", "name": None})
    assert changed == dict(full, bio="Learning Spring", updatedAt=changed["updatedAt"])
    call("PATCH", "developers/1", {"skillIds": [9999]}, 404)
    assert call("GET", "developers/search?skill=java") == [changed]
    assert call("GET", "developers/search?skill=Python") == []
    assert call("GET", "projects/developers/1") == []

    other = dict(person, name="Ria", email="ria@example.org", phoneNumber="+919000000002", skillIds=[])
    second = call("POST", dev, other, 201)
    call("PATCH", "developers/2", {"email": person["email"]}, 409)
    call("PUT", "developers/2", dict(other, phoneNumber=person["phoneNumber"]), 409)
    assert call("GET", "developers/2") == second

    project = dict(projectTitle="Cash", description="Simple budget", ownerId=1, skillIds=[5])
    call("POST", proj, dict(project, ownerId=9999), 404)
    p = call("POST", proj, project, 201)
    assert set(p) == {"id", "projectTitle", "description", "ownerId", "githubUrl", "techStack", "createdAt"}
    assert call("GET", "projects/1") == p and call("GET", proj) == [p]
    call("PUT", "projects/1", {"projectTitle": "Incomplete"}, 400)
    project.update(projectTitle="CashXcel", skillIds=[1, 3])
    full = call("PUT", "projects/1", project)
    assert full["createdAt"] == p["createdAt"] and full["projectTitle"] == "CashXcel"
    changed = call("PATCH", "projects/1", {"description": "Track expenses", "ownerId": None})
    assert changed == dict(full, description="Track expenses")
    assert call("GET", "projects/search?skill=JAVA") == [changed]
    assert call("GET", "projects/search?skill=SQL") == []
    call("PATCH", "projects/1", {"ownerId": 9999}, 404)
    assert call("PATCH", "projects/1", {"ownerId": 2})["ownerId"] == 2
    assert call("GET", "projects/developers/1") == []
    assert call("GET", "projects/developers/2")[0]["id"] == 1
    assert call("PATCH", "projects/1", {"ownerId": 1}) == changed
    for path in ["developers/9999", "projects/9999", "projects/developers/9999"]:
        call("GET", path, status=404)


if __name__ == "__main__":
    if "--restart" not in sys.argv:
        check_api()
    check_saved()
    print("Checks passed")
